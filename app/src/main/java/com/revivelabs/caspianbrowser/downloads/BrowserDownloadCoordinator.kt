package com.revivelabs.caspianbrowser.downloads

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.revivelabs.caspianbrowser.engine.BrowserSessionManager
import com.revivelabs.caspianbrowser.engine.api.BrowserCookieHeaderProvider
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadAction
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.caspianbrowser.nativecore.NativeDownloadHistoryStore
import com.revivelabs.caspianbrowser.nativecore.NativeHttpDownloadManager
import com.revivelabs.caspianbrowser.profiles.BrowserProfileStore
import com.revivelabs.caspianbrowser.storage.DownloadFileStore
import java.io.File
import java.util.UUID
import java.util.concurrent.ExecutorService

/** Process-owned download tracking; it does not retain an Activity. */
class BrowserDownloadCoordinator internal constructor(
    context: Context,
    private val sessions: BrowserSessionManager,
    private val profiles: BrowserProfileStore,
    private val publisher: ExecutorService,
    private val nativeDownloads: NativeHttpDownloadManager
) {
    private val fileStore = DownloadFileStore(context)
    private val historyStore = NativeDownloadHistoryStore(context)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val records = LinkedHashMap<String, BrowserDownloadRecord>()
    private val nativeRecords = LinkedHashMap<String, BrowserDownloadRecord>()
    private val nativeTransfers = LinkedHashMap<String, NativeTransfer>()
    private val nativeNames = mutableMapOf<String, String>()
    private val nativeOwnedPaths = mutableSetOf<String>()
    private val pendingFallbacks = mutableMapOf<String, String>()
    private val publishingPaths = mutableSetOf<String>()
    private val privatePaths = mutableMapOf<String, String>()
    private val privateDestinations = mutableMapOf<String, PrivateDestination>()
    private val normalSubscriptions = mutableMapOf<String, BrowserDownloadSubscription>()
    private val loadedDownloadProfiles = mutableSetOf<String>()
    private val loadingDownloadProfiles = mutableSetOf<String>()
    private var privateSubscription: BrowserDownloadSubscription? = null
    private var privateContextActive = false

    init {
        fileStore.cleanupPrivateStaging()
        restoreNativeHistory()
        restoreNativeCheckpoints()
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

        if (!isNativeEligible(request) || (request.isPrivate && !privateContextActive)) {
            request.allow(stagingPath)
            return true
        }

        val operationId = UUID.randomUUID().toString()
        val operationProfileId = if (request.isPrivate) {
            NativeHttpDownloadManager.PRIVATE_PROFILE_PREFIX + UUID.randomUUID()
        } else {
            request.profileId ?: "default"
        }
        val transfer = NativeTransfer(
            operationId = operationId,
            operationProfileId = operationProfileId,
            profileId = request.profileId,
            isPrivate = request.isPrivate,
            url = request.url,
            mimeType = request.mimeType,
            stagingPath = stagingPath,
            cookieProvider = request.cookieHeaderProvider,
            request = request,
            callbackPending = true,
            startTimeMillis = System.currentTimeMillis()
        )
        nativeTransfers[operationId] = transfer
        nativeNames[operationId] = request.suggestedName
        nativeOwnedPaths += stagingPath
        putNativeRecord(transfer, "IN_PROGRESS", 0L, -1L, false, false)
        if (!startNative(transfer)) fallbackToCefrium(transfer)
        return true
    }

    fun setPrivateContextActive(active: Boolean): Boolean {
        if (active) {
            if (!nativeDownloads.setPrivateContextActive(true)) return false
            privateContextActive = true
            if (privateSubscription == null) {
                privateSubscription = sessions.observeDownloads(
                    null, true, BrowserDownloadObserver(::onDownloadChanged)
                )
            }
            return true
        }

        privateContextActive = false
        if (!nativeDownloads.setPrivateContextActive(false)) return false
        privateSubscription?.close()
        privateSubscription = null
        nativeTransfers.values.filter { it.isPrivate }.toList().forEach { transfer ->
            transfer.request?.takeIf { transfer.callbackPending }?.cancel()
            val isPublishing = synchronized(publishingPaths) {
                transfer.stagingPath in publishingPaths
            }
            if (!isPublishing) fileStore.discard(transfer.stagingPath)
            nativeRecords.remove(transfer.operationId)
            historyStore.remove(transfer.operationId)
            nativeTransfers.remove(transfer.operationId)
            nativeNames.remove(transfer.operationId)
            nativeOwnedPaths.remove(transfer.stagingPath)
            privateDestinations.remove(transfer.stagingPath)
        }
        privateDestinations.keys.toList()
            .filterNot { path -> synchronized(publishingPaths) { path in publishingPaths } }
            .forEach(fileStore::discard)
        privateDestinations.clear()
        privatePaths.clear()
        return true
    }

    fun refresh(onComplete: (() -> Unit)? = null) {
        records.clear()
        loadedDownloadProfiles.clear()
        loadingDownloadProfiles.clear()
        syncNormalProfiles()
        val profileIds = profiles.profiles().map { it.id }
        if (profileIds.isEmpty()) {
            recoverStagedFilesWithoutEngineRecords()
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
                if (remaining == 0) {
                    recoverStagedFilesWithoutEngineRecords()
                    onComplete?.invoke()
                }
            }
        }
    }

    fun removeProfile(profileId: String) {
        normalSubscriptions.remove(profileId)?.close()
        loadedDownloadProfiles -= profileId
        loadingDownloadProfiles -= profileId
        records.values.filter { it.profileId == profileId }
            .forEach {
                if (!File(it.filePath).isFile) fileStore.forgetDisplayName(it.filePath)
            }
        records.entries.removeAll { it.value.profileId == profileId }
        nativeRecords.values.filter { it.profileId == profileId }
            .forEach {
                if (!File(it.filePath).isFile) fileStore.forgetDisplayName(it.filePath)
                nativeNames.remove(it.id)
                nativeOwnedPaths.remove(it.filePath)
            }
        nativeRecords.entries.removeAll { it.value.profileId == profileId }
        historyStore.removeProfile(profileId)
        nativeTransfers.values.filter { it.profileId == profileId }
            .map { it.operationId }.forEach { nativeTransfers.remove(it) }
        pendingFallbacks.entries.removeAll { it.value == profileId }
        nativeDownloads.removeProfileCheckpoints(profileId)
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
        return profileId in pendingFallbacks.values || records.values.any {
            it.profileId == profileId && it.state !in TERMINAL_DOWNLOAD_STATES
        } || nativeRecords.values.any {
            it.profileId == profileId && it.state !in TERMINAL_DOWNLOAD_STATES
        }
    }

    fun records(): List<BrowserDownloadRecord> =
        (records.values + nativeRecords.values)
            .sortedByDescending(BrowserDownloadRecord::startTimeMillis)

    fun displayName(record: BrowserDownloadRecord): String =
        nativeNames[record.id]
            ?: fileStore.rememberedFileName(record.filePath)
            ?: record.filePath.substringAfterLast('/').ifBlank { record.url }

    fun forgetRecord(record: BrowserDownloadRecord) {
        nativeTransfers.remove(record.id)?.let { transfer ->
            nativeDownloads.removeCheckpoint(
                transfer.operationProfileId, transfer.operationId, transfer.isPrivate
            )
            nativeOwnedPaths.remove(transfer.stagingPath)
        }
        nativeNames.remove(record.id)
        nativeRecords.remove(record.id)
        historyStore.remove(record.id)
        fileStore.forgetDisplayName(record.filePath)
    }

    fun controlDownload(
        record: BrowserDownloadRecord,
        action: BrowserDownloadAction,
        callback: (Boolean) -> Unit
    ) {
        val transfer = nativeTransfers[record.id]
        if (transfer == null) {
            if (nativeRecords.containsKey(record.id)) {
                val removed = action == BrowserDownloadAction.REMOVE
                if (removed) {
                    nativeRecords.remove(record.id)
                    nativeNames.remove(record.id)
                    historyStore.remove(record.id)
                    fileStore.discard(record.filePath)
                }
                callback(removed)
                return
            }
            sessions.controlDownload(
                record.profileId, record.isPrivate, record.id, action, callback
            )
            return
        }
        val changed = when (action) {
            BrowserDownloadAction.PAUSE -> {
                if (!transfer.running) false
                else nativeDownloads.control(transfer.operationId, pause = true)
            }
            BrowserDownloadAction.RESUME -> {
                if (transfer.running) false else startNative(transfer)
            }
            BrowserDownloadAction.CANCEL -> {
                transfer.cancelRequested = true
                if (transfer.running) {
                    nativeDownloads.control(transfer.operationId, pause = false)
                } else {
                    val discarded = nativeDownloads.discardPaused(
                        transfer.operationProfileId,
                        transfer.operationId,
                        transfer.isPrivate,
                        File(transfer.stagingPath)
                    )
                    if (discarded) finishCanceled(transfer)
                    discarded
                }
            }
            BrowserDownloadAction.REMOVE -> {
                val isPublishing = synchronized(publishingPaths) {
                    transfer.stagingPath in publishingPaths
                }
                if (record.state !in TERMINAL_DOWNLOAD_STATES || transfer.running || isPublishing) false
                else {
                    nativeDownloads.removeCheckpoint(
                        transfer.operationProfileId, transfer.operationId, transfer.isPrivate
                    )
                    nativeTransfers.remove(transfer.operationId)
                    nativeRecords.remove(transfer.operationId)
                    nativeNames.remove(transfer.operationId)
                    nativeOwnedPaths.remove(transfer.stagingPath)
                    fileStore.discard(transfer.stagingPath)
                    true
                }
            }
        }
        callback(changed)
    }

    private fun isNativeEligible(request: BrowserDownloadRequest): Boolean {
        val uri = Uri.parse(request.url)
        return request.method.equals("GET", true) &&
            (uri.scheme.equals("http", true) || uri.scheme.equals("https", true)) &&
            !uri.host.isNullOrBlank() && uri.userInfo == null
    }

    private fun startNative(transfer: NativeTransfer): Boolean {
        if (transfer.isPrivate && !privateContextActive) return false
        transfer.running = true
        transfer.cancelRequested = false
        putNativeRecord(
            transfer, "IN_PROGRESS", transfer.receivedBytes, transfer.totalBytes, false,
            transfer.receivedBytes > 0L
        )
        val started = nativeDownloads.start(
            profileId = transfer.operationProfileId,
            operationId = transfer.operationId,
            url = transfer.url,
            cookieProvider = transfer.cookieProvider,
            destination = File(transfer.stagingPath),
            mimeType = transfer.mimeType,
            isPrivate = transfer.isPrivate,
            onProgress = { received, total ->
                mainHandler.post {
                    if (nativeTransfers[transfer.operationId] === transfer && transfer.running) {
                        transfer.receivedBytes = received
                        transfer.totalBytes = total
                        putNativeRecord(transfer, "IN_PROGRESS", received, total, false, false)
                    }
                }
            },
            onFinished = { result ->
                mainHandler.post { handleNativeFinished(transfer, result) }
            }
        )
        if (!started) {
            transfer.running = false
            putNativeRecord(
                transfer, "INTERRUPTED", transfer.receivedBytes, transfer.totalBytes,
                false, true
            )
        }
        return started
    }

    private fun handleNativeFinished(
        transfer: NativeTransfer,
        result: Result<com.revivelabs.caspianbrowser.nativecore.NativeHttpDownloadRunResult>
    ) {
        if (nativeTransfers[transfer.operationId] !== transfer) {
            if (result.isSuccess) fileStore.discard(transfer.stagingPath)
            return
        }
        transfer.running = false
        result.fold(
            onSuccess = { completed ->
                if (completed.isPaused) {
                    transfer.receivedBytes = completed.bytesWritten
                    transfer.totalBytes = completed.totalBytes
                    putNativeRecord(
                        transfer, "IN_PROGRESS", completed.bytesWritten, completed.totalBytes,
                        true, true
                    )
                } else if (
                    completed.mimeType?.equals("text/html", true) == true &&
                    !transfer.mimeType.equals("text/html", true)
                ) {
                    File(transfer.stagingPath).delete()
                    if (transfer.callbackPending) {
                        fallbackToCefrium(transfer)
                    } else {
                        putNativeRecord(
                            transfer, "INTERRUPTED", 0L, completed.totalBytes,
                            false, true
                        )
                    }
                } else {
                    if (transfer.callbackPending) {
                        transfer.request?.cancel()
                        transfer.callbackPending = false
                    }
                    transfer.request = null
                    transfer.receivedBytes = completed.bytesWritten
                    transfer.totalBytes = completed.totalBytes
                    transfer.mimeType = completed.mimeType ?: transfer.mimeType
                    putNativeRecord(
                        transfer, "COMPLETE", completed.bytesWritten, completed.totalBytes,
                        false, false
                    )
                    publishNative(transfer)
                }
            },
            onFailure = { error ->
                if (transfer.cancelRequested || (transfer.isPrivate && !privateContextActive)) {
                    finishCanceled(transfer)
                } else if (transfer.callbackPending && transfer.request != null) {
                    fallbackToCefrium(transfer)
                } else {
                    putNativeRecord(
                        transfer, "INTERRUPTED", transfer.receivedBytes, transfer.totalBytes,
                        false, true
                    )
                }
            }
        )
    }

    private fun fallbackToCefrium(transfer: NativeTransfer) {
        transfer.running = false
        val request = transfer.request
        if (request != null && transfer.callbackPending &&
            (!transfer.isPrivate || privateContextActive)
        ) {
            File(transfer.stagingPath).delete()
            File(transfer.stagingPath + PART_SUFFIX).delete()
            nativeRecords.remove(transfer.operationId)
            nativeTransfers.remove(transfer.operationId)
            nativeNames.remove(transfer.operationId)
            nativeOwnedPaths.remove(transfer.stagingPath)
            if (!transfer.isPrivate) {
                pendingFallbacks[transfer.stagingPath] = transfer.profileId ?: "default"
            }
            runCatching { request.allow(transfer.stagingPath) }
                .onFailure {
                    pendingFallbacks.remove(transfer.stagingPath)
                    request.cancel()
                    fileStore.discard(transfer.stagingPath)
                }
        } else {
            putNativeRecord(
                transfer, "INTERRUPTED", transfer.receivedBytes, transfer.totalBytes,
                false, true
            )
        }
    }

    private fun finishCanceled(transfer: NativeTransfer) {
        if (transfer.callbackPending) transfer.request?.cancel()
        transfer.callbackPending = false
        transfer.request = null
        transfer.running = false
        fileStore.discard(transfer.stagingPath)
        privateDestinations.remove(transfer.stagingPath)
        nativeDownloads.removeCheckpoint(
            transfer.operationProfileId, transfer.operationId, transfer.isPrivate
        )
        putNativeRecord(
            transfer, "CANCELED", transfer.receivedBytes, transfer.totalBytes,
            false, false
        )
    }

    private fun publishNative(transfer: NativeTransfer) {
        val target = if (transfer.isPrivate) {
            privateDestinations.remove(transfer.stagingPath) ?: return
        } else {
            if (!fileStore.hasRememberedDestination(transfer.stagingPath)) return
            PrivateDestination(
                fileStore.rememberedDestination(transfer.stagingPath),
                fileStore.rememberedFileName(transfer.stagingPath)
                    ?: transfer.stagingPath.substringAfterLast('/')
            )
        }
        val record = nativeRecords[transfer.operationId] ?: return
        synchronized(publishingPaths) {
            if (!publishingPaths.add(transfer.stagingPath)) return
        }
        publisher.execute {
            runCatching {
                if (target.destination == null) {
                    fileStore.publishToDownloads(
                        transfer.stagingPath, target.fileName, record.mimeType
                    )
                } else {
                    fileStore.publishToUri(transfer.stagingPath, target.destination)
                }
            }.onFailure {
                if (transfer.isPrivate) fileStore.discard(transfer.stagingPath)
            }
            synchronized(publishingPaths) { publishingPaths.remove(transfer.stagingPath) }
        }
    }

    private fun putNativeRecord(
        transfer: NativeTransfer,
        state: String,
        received: Long,
        total: Long,
        paused: Boolean,
        canResume: Boolean
    ) {
        val previous = nativeRecords[transfer.operationId]
        val record = BrowserDownloadRecord(
            id = transfer.operationId,
            profileId = transfer.profileId,
            isPrivate = transfer.isPrivate,
            url = transfer.url,
            filePath = transfer.stagingPath,
            mimeType = transfer.mimeType,
            receivedBytes = received.coerceAtLeast(0L),
            totalBytes = total,
            state = state,
            interruptionReason = 0,
            canResume = canResume,
            isPaused = paused,
            startTimeMillis = transfer.startTimeMillis,
            endTimeMillis = if (state in TERMINAL_DOWNLOAD_STATES) {
                previous?.endTimeMillis?.takeIf { it > 0L } ?: System.currentTimeMillis()
            } else 0L
        )
        nativeRecords[transfer.operationId] = record
        val durableStateChanged = previous == null || previous.state != record.state ||
            previous.isPaused != record.isPaused || previous.canResume != record.canResume ||
            previous.endTimeMillis != record.endTimeMillis
        if (durableStateChanged && !record.isPrivate && record.profileId != null) {
            val name = nativeNames[record.id]
                ?: fileStore.rememberedFileName(record.filePath)
                ?: record.filePath.substringAfterLast('/')
            runCatching { historyStore.save(record, name) }
        }
    }

    private fun restoreNativeHistory() {
        val validProfiles = profiles.profiles().mapTo(mutableSetOf()) { it.id }
        historyStore.loadAll().forEach { entry ->
            val record = entry.record
            val profileId = record.profileId
            if (profileId == null || profileId !in validProfiles) {
                historyStore.remove(record.id)
                return@forEach
            }
            val stagedFile = File(record.filePath)
            val restoredRecord = if (
                record.state != "CANCELED" && stagedFile.isFile
            ) {
                val length = stagedFile.length()
                record.copy(
                    receivedBytes = length,
                    totalBytes = length,
                    state = "COMPLETE",
                    canResume = false,
                    isPaused = false,
                    endTimeMillis = record.endTimeMillis.takeIf { it > 0L }
                        ?: System.currentTimeMillis()
                )
            } else record
            nativeRecords[record.id] = restoredRecord
            nativeNames[record.id] = entry.displayName
            if (restoredRecord !== record) {
                runCatching { historyStore.save(restoredRecord, entry.displayName) }
            }
            val needsPublish = restoredRecord.state == "COMPLETE" && stagedFile.isFile &&
                fileStore.hasRememberedDestination(record.filePath)
            val needsResume = restoredRecord.state == "INTERRUPTED"
            if (needsPublish || needsResume) {
                val transfer = NativeTransfer(
                    operationId = restoredRecord.id,
                    operationProfileId = profileId,
                    profileId = profileId,
                    isPrivate = false,
                    url = restoredRecord.url,
                    mimeType = restoredRecord.mimeType,
                    stagingPath = restoredRecord.filePath,
                    cookieProvider = sessions.cookieHeaderProvider(profileId, false),
                    request = null,
                    callbackPending = false,
                    startTimeMillis = restoredRecord.startTimeMillis,
                    receivedBytes = restoredRecord.receivedBytes,
                    totalBytes = restoredRecord.totalBytes
                )
                nativeTransfers[restoredRecord.id] = transfer
                if (needsPublish) {
                    putNativeRecord(
                        transfer, "COMPLETE", restoredRecord.receivedBytes,
                        restoredRecord.totalBytes, false, false
                    )
                    publishNative(transfer)
                }
            }
        }
    }

    private fun restoreNativeCheckpoints() {
        val validProfiles = profiles.profiles().mapTo(mutableSetOf()) { it.id }
        val checkpoints = nativeDownloads.loadNormalCheckpoints()
        fileStore.cleanupOrphanedPartialFiles(checkpoints
            .filter { it.profileId in validProfiles }
            .mapTo(mutableSetOf()) { it.stagingPath })
        checkpoints.forEach { checkpoint ->
            val stagingPath = checkpoint.stagingPath.removeSuffix(PART_SUFFIX)
            if (checkpoint.profileId !in validProfiles) {
                nativeDownloads.removeCheckpoint(
                    checkpoint.profileId, checkpoint.operationId, false
                )
                fileStore.discard(stagingPath)
                return@forEach
            }
            val finalFile = File(stagingPath)
            if (finalFile.isFile) {
                if (finalFile.length() == checkpoint.totalBytes) {
                    val completedTransfer = NativeTransfer(
                        operationId = checkpoint.operationId,
                        operationProfileId = checkpoint.profileId,
                        profileId = checkpoint.profileId,
                        isPrivate = false,
                        url = checkpoint.sourceUrl,
                        mimeType = checkpoint.mimeType ?: "application/octet-stream",
                        stagingPath = stagingPath,
                        cookieProvider = sessions.cookieHeaderProvider(checkpoint.profileId, false),
                        request = null,
                        callbackPending = false,
                        startTimeMillis = checkpoint.updatedAtMillis,
                        receivedBytes = checkpoint.totalBytes,
                        totalBytes = checkpoint.totalBytes
                    )
                    nativeTransfers[completedTransfer.operationId] = completedTransfer
                    nativeNames[completedTransfer.operationId] =
                        fileStore.rememberedFileName(stagingPath) ?: stagingPath.substringAfterLast('/')
                    nativeDownloads.removeCheckpoint(
                        checkpoint.profileId, checkpoint.operationId, false
                    )
                    putNativeRecord(
                        completedTransfer, "COMPLETE", checkpoint.totalBytes,
                        checkpoint.totalBytes, false, false
                    )
                    publishNative(completedTransfer)
                } else {
                    nativeDownloads.discardPaused(
                        checkpoint.profileId,
                        checkpoint.operationId,
                        false,
                        finalFile
                    )
                    fileStore.discard(stagingPath)
                }
                return@forEach
            }
            val received = checkpoint.completedRanges.sumOf { it.endInclusive - it.start + 1L }
            val transfer = NativeTransfer(
                operationId = checkpoint.operationId,
                operationProfileId = checkpoint.profileId,
                profileId = checkpoint.profileId,
                isPrivate = false,
                url = checkpoint.sourceUrl,
                mimeType = checkpoint.mimeType ?: "application/octet-stream",
                stagingPath = stagingPath,
                cookieProvider = sessions.cookieHeaderProvider(checkpoint.profileId, false),
                request = null,
                callbackPending = false,
                startTimeMillis = checkpoint.updatedAtMillis,
                receivedBytes = received,
                totalBytes = checkpoint.totalBytes
            )
            nativeTransfers[transfer.operationId] = transfer
            nativeNames[transfer.operationId] =
                fileStore.rememberedFileName(stagingPath) ?: stagingPath.substringAfterLast('/')
            putNativeRecord(
                transfer, "INTERRUPTED", received, checkpoint.totalBytes, true, true
            )
        }
    }

    /**
     * A native transfer can finish its atomic staging rename just before process death,
     * before its coordinator callback publishes the file. Cefrium has no record for
     * that native operation, so recover only staged files with saved destinations
     * that are absent from both engine and native record sets.
     */
    private fun recoverStagedFilesWithoutEngineRecords() {
        fileStore.stagedFilesAwaitingPublish().forEach { file ->
            val path = file.absolutePath
            if (records.values.any { it.filePath == path } ||
                nativeRecords.values.any { it.filePath == path }
            ) return@forEach
            val target = PrivateDestination(
                fileStore.rememberedDestination(path),
                fileStore.rememberedFileName(path) ?: file.name
            )
            val shouldPublish = synchronized(publishingPaths) { publishingPaths.add(path) }
            if (!shouldPublish) return@forEach
            publisher.execute {
                runCatching {
                    if (target.destination == null) {
                        fileStore.publishToDownloads(path, target.fileName, "application/octet-stream")
                    } else {
                        fileStore.publishToUri(path, target.destination)
                    }
                }
                synchronized(publishingPaths) { publishingPaths.remove(path) }
            }
        }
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
            if (record.filePath.isNotBlank()) pendingFallbacks.remove(record.filePath)
        }

        if (record.state == "CANCELED") {
            if (record.filePath in nativeOwnedPaths || previousPath in nativeOwnedPaths) return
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

    private data class NativeTransfer(
        val operationId: String,
        val operationProfileId: String,
        val profileId: String?,
        val isPrivate: Boolean,
        val url: String,
        var mimeType: String,
        val stagingPath: String,
        val cookieProvider: BrowserCookieHeaderProvider,
        var request: BrowserDownloadRequest?,
        var callbackPending: Boolean,
        val startTimeMillis: Long,
        var receivedBytes: Long = 0L,
        var totalBytes: Long = -1L,
        var running: Boolean = false,
        var cancelRequested: Boolean = false
    )

    private data class PrivateDestination(
        val destination: Uri?,
        val fileName: String
    )

    private companion object {
        const val PART_SUFFIX = ".part"
        val TERMINAL_DOWNLOAD_STATES = setOf("COMPLETE", "CANCELED")
    }
}
