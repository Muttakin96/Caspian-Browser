package com.revivelabs.arcanebrowser.downloads

import android.content.Context
import android.net.Uri
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.arcanebrowser.storage.DownloadFileStore
import java.util.concurrent.ExecutorService

/** Process-owned download tracking; it does not retain an Activity. */
class BrowserDownloadCoordinator(
    context: Context,
    private val sessions: BrowserSessionManager,
    private val publisher: ExecutorService
) {
    private val fileStore = DownloadFileStore(context)
    private val records = LinkedHashMap<String, BrowserDownloadRecord>()
    private val publishingPaths = mutableSetOf<String>()
    private val privatePaths = mutableMapOf<String, String>()
    private val privateDestinations = mutableMapOf<String, PrivateDestination>()
    private val normalSubscription: BrowserDownloadSubscription
    private var privateSubscription: BrowserDownloadSubscription? = null

    init {
        fileStore.cleanupPrivateStaging()
        normalSubscription = sessions.observeDownloads(
            "default",
            false,
            BrowserDownloadObserver(::onDownloadChanged)
        )
        sessions.getDownloads("default", false) { downloads ->
            downloads.forEach(::onDownloadChanged)
        }
    }

    fun beginDownload(request: BrowserDownloadRequest, destination: Uri?): Boolean {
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
                null,
                true,
                BrowserDownloadObserver(::onDownloadChanged)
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
        sessions.getDownloads("default", false) { downloads ->
            records.clear()
            downloads.forEach(::onDownloadChanged)
            onComplete?.invoke()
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

    private fun onDownloadChanged(record: BrowserDownloadRecord) {
        val previousPath = if (record.isPrivate) {
            privatePaths[record.id].orEmpty()
        } else {
            records[record.id]?.filePath.orEmpty()
        }
        if (record.isPrivate) {
            if (record.filePath.isNotBlank()) privatePaths[record.id] = record.filePath
        } else {
            records[record.id] = record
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
            synchronized(publishingPaths) {
                publishingPaths.remove(record.filePath)
            }
            if (result.isFailure && record.isPrivate) {
                fileStore.discard(record.filePath)
            }
        }
    }

    private data class PrivateDestination(
        val destination: Uri?,
        val fileName: String
    )
}
