package com.revivelabs.arcanebrowser.downloads

import android.content.Context
import android.net.Uri
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.arcanebrowser.profiles.BrowserProfileStore
import com.revivelabs.arcanebrowser.storage.DownloadFileStore
import java.util.concurrent.ExecutorService

/** Process-owned download tracking; it does not retain an Activity. */
class BrowserDownloadCoordinator(
    context: Context,
    private val sessions: BrowserSessionManager,
    private val profiles: BrowserProfileStore,
    private val publisher: ExecutorService
) {
    private val fileStore = DownloadFileStore(context)
    private val records = LinkedHashMap<String, BrowserDownloadRecord>()
    private val publishingPaths = mutableSetOf<String>()
    private val privatePaths = mutableMapOf<String, String>()
    private val privateDestinations = mutableMapOf<String, PrivateDestination>()
    private val normalSubscriptions = mutableMapOf<String, BrowserDownloadSubscription>()
    private val loadedDownloadProfiles = mutableSetOf<String>()
    private val loadingDownloadProfiles = mutableSetOf<String>()
    private var privateSubscription: BrowserDownloadSubscription? = null

    init {
        fileStore.cleanupPrivateStaging()
        syncNormalProfiles()
        refresh()
    }

    fun beginDownload(request: BrowserDownloadRequest, destination: Uri?): Boolean {
        syncNormalProfiles()
        val stagingPath = runCatching {
            fileStore.stagingPath(request.suggestedName, request.isPrivate)
        }.getOrElse {
            request.cancel()
            return false
        }
        if (request.isPrivate) {
            privateDestinations[stagingPath] = PrivateDestination(destination, request.suggestedName)
        } else if (!fileStore.rememberDestination(stagingPath, destination, request.suggestedName)) {
            request.cancel()
            return false
        }
        request.allow(stagingPath)
        return true
    }

    fun setPrivateContextActive(active: Boolean) {
        if (active && privateSubscription == null) {
            privateSubscription = sessions.observeDownloads(
                null, true, BrowserDownloadObserver(::onDownloadChanged)
            )
        } else if (!active) {
            privateSubscription?.close()
            privateSubscription = null
            privateDestinations.keys.toList()
                .filterNot { path -> synchronized(publishingPaths) { path in publishingPaths } }
                .forEach(fileStore::discard)
            privateDestinations.clear()
            privatePaths.clear()
        }
    }

    fun refresh(onComplete: (() -> Unit)? = null) {
        records.clear()
        loadedDownloadProfiles.clear()
        loadingDownloadProfiles.clear()
        syncNormalProfiles()
        val profileIds = profiles.profiles().map { it.id }
        if (profileIds.isEmpty()) {
            onComplete?.invoke()
            return
        }
        var remaining = profileIds.size
        profileIds.forEach { profileId ->
            loadingDownloadProfiles += profileId
            sessions.getDownloads(profileId, false) { downloads ->
                downloads.forEach(::onDownloadChanged)
                loadedDownloadProfiles += profileId
                loadingDownloadProfiles -= profileId
                remaining--
                if (remaining == 0) onComplete?.invoke()
            }
        }
    }

    fun removeProfile(profileId: String) {
        normalSubscriptions.remove(profileId)?.close()
        loadedDownloadProfiles -= profileId
        loadingDownloadProfiles -= profileId
        records.values.filter { it.profileId == profileId }
            .forEach { fileStore.forgetDisplayName(it.filePath) }
        records.entries.removeAll { it.value.profileId == profileId }
    }

    /** Any non-terminal transfer prevents profile deletion, including paused/interrupted items. */
    fun hasUnfinishedDownloads(profileId: String): Boolean {
        if (profileId !in loadedDownloadProfiles) {
            syncNormalProfiles()
            if (loadingDownloadProfiles.add(profileId)) {
                sessions.getDownloads(profileId, false) { downloads ->
                    downloads.forEach(::onDownloadChanged)
                    loadedDownloadProfiles += profileId
                    loadingDownloadProfiles -= profileId
                }
            }
            return true
        }
        return records.values.any {
            it.profileId == profileId && it.state !in TERMINAL_DOWNLOAD_STATES
        }
    }

    fun records(): List<BrowserDownloadRecord> =
        records.values.sortedByDescending(BrowserDownloadRecord::startTimeMillis)

    fun displayName(record: BrowserDownloadRecord): String =
        fileStore.rememberedFileName(record.filePath)
            ?: record.filePath.substringAfterLast('/').ifBlank { record.url }

    fun forgetRecord(record: BrowserDownloadRecord) {
        fileStore.forgetDisplayName(record.filePath)
    }

    private fun syncNormalProfiles() {
        profiles.profiles().forEach { profile ->
            if (normalSubscriptions.containsKey(profile.id)) return@forEach
            normalSubscriptions[profile.id] = sessions.observeDownloads(
                profile.id, false, BrowserDownloadObserver(::onDownloadChanged)
            )
        }
        val validIds = profiles.profiles().mapTo(mutableSetOf()) { it.id }
        normalSubscriptions.keys.toList().filterNot(validIds::contains).forEach(::removeProfile)
    }

    private fun recordKey(record: BrowserDownloadRecord) =
        "${record.profileId ?: "default"}|${record.id}"

    private fun onDownloadChanged(record: BrowserDownloadRecord) {
        val key = recordKey(record)
        val previousPath = if (record.isPrivate) {
            privatePaths[record.id].orEmpty()
        } else {
            records[key]?.filePath.orEmpty()
        }
        if (record.isPrivate) {
            if (record.filePath.isNotBlank()) privatePaths[record.id] = record.filePath
        } else {
            records[key] = record
        }

        if (record.state == "CANCELED") {
            val path = record.filePath.ifBlank { previousPath }
            if (path.isNotBlank()) {
                fileStore.discard(path)
                privateDestinations.remove(path)
            }
            privatePaths.remove(record.id)
            return
        }
        if (record.state != "COMPLETE" || record.filePath.isBlank()) return
        val target = if (record.isPrivate) {
            privateDestinations.remove(record.filePath) ?: return
        } else {
            if (!fileStore.hasRememberedDestination(record.filePath)) return
            PrivateDestination(
                fileStore.rememberedDestination(record.filePath),
                fileStore.rememberedFileName(record.filePath)
                    ?: record.filePath.substringAfterLast('/')
            )
        }
        privatePaths.remove(record.id)
        val shouldPublish = synchronized(publishingPaths) { publishingPaths.add(record.filePath) }
        if (!shouldPublish) return
        publisher.execute {
            val result = runCatching {
                if (target.destination == null) {
                    fileStore.publishToDownloads(record.filePath, target.fileName, record.mimeType)
                } else {
                    fileStore.publishToUri(record.filePath, target.destination)
                }
            }
            synchronized(publishingPaths) { publishingPaths.remove(record.filePath) }
            if (result.isFailure && record.isPrivate) fileStore.discard(record.filePath)
        }
    }

    private data class PrivateDestination(
        val destination: Uri?,
        val fileName: String
    )

    private companion object {
        val TERMINAL_DOWNLOAD_STATES = setOf("COMPLETE", "CANCELED")
    }
}
