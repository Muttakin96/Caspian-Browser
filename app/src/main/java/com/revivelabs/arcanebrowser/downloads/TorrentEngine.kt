package com.revivelabs.caspianbrowser.downloads

import android.net.Uri
import android.os.SystemClock
import com.revivelabs.caspianbrowser.settings.BrowserPreferences
import org.libtorrent4j.AddTorrentParams
import org.libtorrent4j.AlertListener
import org.libtorrent4j.SessionManager
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.TorrentStatus
import org.libtorrent4j.Vectors
import org.libtorrent4j.TorrentFlags
import org.libtorrent4j.alerts.AddTorrentAlert
import org.libtorrent4j.alerts.Alert
import org.libtorrent4j.alerts.AlertType
import org.libtorrent4j.alerts.SaveResumeDataAlert
import org.libtorrent4j.alerts.TorrentAlert
import org.libtorrent4j.alerts.TorrentRemovedAlert
import org.libtorrent4j.swig.libtorrent
import org.libtorrent4j.swig.torrent_flags_t
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

data class TorrentSnapshot(
    val id: String,
    val name: String,
    val state: String,
    val progress: Float,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val uploadedBytes: Long,
    val downloadBytesPerSecond: Int,
    val uploadBytesPerSecond: Int,
    val isPaused: Boolean
)

/**
 * Owns one native libtorrent session. Session mutations run on its worker,
 * except immediate completion and system-stop pauses needed for safe shutdown.
 * Alert callbacks are otherwise marshalled onto the worker. Listener callbacks also run
 * on that worker and must be dispatched before touching Android views.
 */
class TorrentEngine(
    private val store: TorrentStore,
    private val preferences: BrowserPreferences,
    private val publisher: TorrentFilePublisher,
    private val worker: ExecutorService = Executors.newSingleThreadExecutor { task ->
        Thread(task, "CaspianTorrentEngine").apply { isDaemon = true }
    }
) {
    fun interface Listener {
        fun onChanged(snapshot: TorrentSnapshot)
    }

    private val session = SessionManager()
    private val handles = ConcurrentHashMap<String, TorrentHandle>()
    private val latestSnapshots = ConcurrentHashMap<String, TorrentSnapshot>()
    private val recordsByPath = ConcurrentHashMap<String, String>()
    private val pendingRemovalDeletePayload = ConcurrentHashMap<String, Boolean>()
    private val pausedIds = ConcurrentHashMap.newKeySet<String>()
    private val pausedStates = ConcurrentHashMap<String, String>()
    private val persistedStates = ConcurrentHashMap<String, String>()
    private val persistedNames = ConcurrentHashMap<String, String>()
    private val publishingIds = ConcurrentHashMap.newKeySet<String>()
    private val publicationFailedIds = ConcurrentHashMap.newKeySet<String>()
    private val publicationExecutor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "CaspianTorrentPublisher").apply { isDaemon = true }
    }

    @Volatile private var started = false
    private var alertListenerRegistered = false
    @Volatile private var lastResumeSnapshotRequestAt = 0L
    @Volatile private var listener: Listener? = null

    private val alerts = object : AlertListener {
        override fun types(): IntArray = intArrayOf(
            AlertType.ADD_TORRENT.swig(),
            AlertType.STATE_UPDATE.swig(),
            AlertType.TORRENT_FINISHED.swig(),
            AlertType.METADATA_RECEIVED.swig(),
            AlertType.METADATA_FAILED.swig(),
            AlertType.SAVE_RESUME_DATA.swig(),
            AlertType.TORRENT_REMOVED.swig()
        )

        override fun alert(alert: Alert<*>) {
            when (alert.type()) {
                AlertType.ADD_TORRENT -> captureTorrentAdded(alert as AddTorrentAlert)
                AlertType.METADATA_RECEIVED -> captureMetadataSave(alert as TorrentAlert<*>)
                AlertType.SAVE_RESUME_DATA -> persistResumeData(alert as SaveResumeDataAlert)
                AlertType.TORRENT_REMOVED -> captureTorrentRemoved(alert as TorrentRemovedAlert)
                AlertType.TORRENT_FINISHED -> captureTorrentFinished(alert as TorrentAlert<*>)
                AlertType.STATE_UPDATE,
                AlertType.METADATA_FAILED -> worker.execute(::publishSnapshots)
                else -> Unit
            }
        }
    }

    fun snapshot(id: String): TorrentSnapshot? = latestSnapshots[id]

    fun applyDownloadAcceleration() {
        worker.execute {
            if (started) session.maxConnections(preferences.torrentConnectionLimit())
        }
    }

    fun setListener(value: Listener?) {
        listener = value
        if (value != null) worker.execute(::publishSnapshots)
    }

    fun start() {
        worker.execute {
            if (!ensureStarted()) return@execute
            val activeRecords = store.records().filter { record ->
                record.state !in setOf("COMPLETED", "PAUSED", "ERROR")
            }
            activeRecords.forEach(::queueAdd)
            if (activeRecords.isEmpty()) stopSessionIfIdle()
        }
    }

    fun add(recordId: String) {
        worker.execute {
            val record = store.records().firstOrNull { it.id == recordId } ?: return@execute
            ensureStarted()
            queueAdd(record)
        }
    }

    fun addMagnet(uri: String, onCreated: (TorrentRecord?) -> Unit = {}) {
        worker.execute {
            runCatching {
                val record = store.addMagnet(uri)
                ensureStarted()
                queueAdd(record)
                store.records().firstOrNull { it.id == record.id }
            }.onSuccess(onCreated).onFailure { onCreated(null) }
        }
    }

    fun importTorrentFile(
        uri: Uri,
        displayName: String?,
        onCreated: (TorrentRecord?) -> Unit = {}
    ) {
        worker.execute {
            runCatching {
                val record = store.importTorrentFile(uri, displayName)
                ensureStarted()
                queueAdd(record)
                store.records().firstOrNull { it.id == record.id }?.takeIf { it.state != "ERROR" }
            }.onSuccess(onCreated).onFailure { onCreated(null) }
        }
    }

    fun publishNow(recordId: String) {
        worker.execute {
            publicationFailedIds -= recordId
            publishCompleted(recordId)
        }
    }

    fun pause(recordId: String) {
        worker.execute {
            handles[recordId]?.takeIf { it.isValid }?.let {
                runCatching {
                    val status = it.status(true)
                    store.updateProgress(recordId, status.totalWanted(), status.totalWantedDone())
                }
                runCatching {
                    it.unsetFlags(TorrentFlags.AUTO_MANAGED)
                    it.pause()
                    it.saveResumeData(TorrentHandle.SAVE_INFO_DICT)
                }
            }
            pausedIds += recordId
            pausedStates[recordId] = "PAUSED"
            persistState(recordId, "PAUSED")
            publishSnapshots()
            stopSessionIfIdle()
        }
    }

    fun saveAllResumeData() {
        val now = SystemClock.elapsedRealtime()
        if (lastResumeSnapshotRequestAt != 0L && now - lastResumeSnapshotRequestAt < RESUME_SNAPSHOT_DEBOUNCE_MS) return
        lastResumeSnapshotRequestAt = now
        worker.execute {
            handles.values.forEach { handle ->
                if (handle.isValid) runCatching { handle.saveResumeData(TorrentHandle.SAVE_INFO_DICT) }
            }
        }
    }

    fun hasActiveTransfers(): Boolean = store.records().any { record ->
        record.state in setOf("QUEUED", "ADDING", "DOWNLOADING", "SEEDING", "FINISHED") &&
            (record.state !in setOf("SEEDING", "FINISHED") || preferences.torrentSeedingEnabled())
    }

    fun pauseAllForInterruption() {
        handles.forEach { (id, handle) ->
            if (id !in pausedIds && handle.isValid) {
                runCatching {
                    val status = handle.status(true)
                    store.updateProgress(id, status.totalWanted(), status.totalWantedDone())
                }
                runCatching {
                    handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
                    handle.pause()
                    handle.saveResumeData(TorrentHandle.SAVE_INFO_DICT)
                }
                pausedIds += id
                pausedStates[id] = "PAUSED"
                persistState(id, "PAUSED")
            }
        }
        worker.execute(::stopSessionIfIdle)
    }

    fun resume(recordId: String) {
        worker.execute {
            pausedIds -= recordId
            pausedStates.remove(recordId)
            val handle = handles[recordId]?.takeIf { it.isValid }
            if (handle != null) {
                handle.resume()
                persistState(recordId, "DOWNLOADING")
            } else {
                val record = store.records().firstOrNull { it.id == recordId } ?: return@execute
                store.update(recordId, "QUEUED")
                persistedStates.remove(recordId)
                ensureStarted()
                queueAdd(record.copy(state = "QUEUED"))
            }
            publishSnapshots()
        }
    }

    fun remove(recordId: String, deletePayload: Boolean) {
        worker.execute {
            val knownHandle = handles[recordId]
            val isPendingAdd = recordsByPath.values.any { it == recordId }
            when {
                knownHandle?.isValid == true -> {
                    pendingRemovalDeletePayload[recordId] = deletePayload
                    knownHandle.unsetFlags(TorrentFlags.AUTO_MANAGED)
                    knownHandle.pause()
                    session.remove(knownHandle)
                }
                knownHandle != null -> {
                    handles.remove(recordId)
                    recordsByPath.entries.removeAll { it.value == recordId }
                    removeStoredRecord(recordId, deletePayload)
                    latestSnapshots.remove(recordId)
                }
                isPendingAdd -> pendingRemovalDeletePayload[recordId] = deletePayload
                else -> {
                    removeStoredRecord(recordId, deletePayload)
                    latestSnapshots.remove(recordId)
                }
            }
            pausedIds -= recordId
            pausedStates.remove(recordId)
            persistedStates.remove(recordId)
            persistedNames.remove(recordId)
            publicationFailedIds.remove(recordId)
            publishSnapshots()
        }
    }

    private fun removeStoredRecord(id: String, deletePayload: Boolean) {
        if (id in publishingIds) {
            publicationExecutor.execute { store.remove(id, deletePayload) }
        } else {
            store.remove(id, deletePayload)
        }
    }

    private fun captureTorrentRemoved(alert: TorrentRemovedAlert) {
        val removedHandle = alert.handle()
        worker.execute { onTorrentRemoved(removedHandle) }
    }

    private fun onTorrentRemoved(removedHandle: TorrentHandle) {
        val id = handles.entries.firstOrNull { it.value == removedHandle }?.key ?: return
        handles.remove(id)
        val deletePayload = pendingRemovalDeletePayload.remove(id) ?: false
        recordsByPath.entries.removeAll { it.value == id }
        pausedIds -= id
        pausedStates.remove(id)
        persistedStates.remove(id)
        persistedNames.remove(id)
        publicationFailedIds.remove(id)
        latestSnapshots.remove(id)
        removeStoredRecord(id, deletePayload)
        publishSnapshots()
    }

    private fun ensureStarted(): Boolean {
        if (started) return false
        session.start()
        session.maxConnections(preferences.torrentConnectionLimit())
        if (!alertListenerRegistered) {
            session.addListener(alerts)
            alertListenerRegistered = true
        }
        started = true
        return true
    }

    private fun queueAdd(record: TorrentRecord) {
        val staging = store.stagingDirectory(record)
        recordsByPath[staging.absolutePath] = record.id
        val shouldRestorePaused = record.state == "PAUSED" || record.state == "COMPLETED" ||
            (record.state in setOf("SEEDING", "FINISHED") && !preferences.torrentSeedingEnabled())
        val restoredPausedState = if (
            record.state in setOf("SEEDING", "FINISHED") && !preferences.torrentSeedingEnabled()
        ) "COMPLETED" else record.state
        val flags = if (shouldRestorePaused) TorrentFlags.PAUSED else torrent_flags_t()
        if (shouldRestorePaused) {
            pausedIds += record.id
            pausedStates[record.id] = restoredPausedState
            persistedStates[record.id] = restoredPausedState
            if (restoredPausedState != record.state) store.update(record.id, restoredPausedState)
        }
        try {
            val metadata = record.metadataPath?.let(::File)?.takeIf { it.isFile }
            val resume = File(record.resumeDataPath).takeIf { it.isFile }
            if (metadata != null) {
                session.download(TorrentInfo(metadata), staging, resume, null, null, flags)
            } else if (record.sourceType == TorrentSourceType.MAGNET) {
                session.download(record.source, staging, flags)
            } else {
                throw IllegalStateException("Torrent metadata is missing")
            }
            if (!shouldRestorePaused) persistState(record.id, "ADDING")
        } catch (error: Exception) {
            recordsByPath.remove(staging.absolutePath)
            val deleteAfterFailedAdd = pendingRemovalDeletePayload.remove(record.id)
            if (deleteAfterFailedAdd != null) {
                removeStoredRecord(record.id, deleteAfterFailedAdd)
            } else {
                persistState(record.id, "ERROR")
            }
            stopSessionIfIdle()
        }
    }

    private fun captureTorrentAdded(alert: AddTorrentAlert) {
        val params = alert.params()
        val savePath = File(params.getSavePath()).absolutePath
        val name = params.getName().takeIf { it.isNotBlank() }
        val handle = alert.handle()
        worker.execute { onTorrentAdded(savePath, name, handle) }
    }

    private fun onTorrentAdded(savePath: String, name: String?, handle: TorrentHandle) {
        val id = recordsByPath[savePath] ?: return
        if (!handle.isValid) {
            val deleteAfterFailedAdd = pendingRemovalDeletePayload.remove(id)
            if (deleteAfterFailedAdd != null) {
                removeStoredRecord(id, deleteAfterFailedAdd)
                recordsByPath.entries.removeAll { it.value == id }
            } else {
                persistState(id, "ERROR")
            }
            stopSessionIfIdle()
            return
        }
        handles[id] = handle
        val pendingDelete = pendingRemovalDeletePayload[id]
        if (pendingDelete != null) {
            handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
            handle.pause()
            session.remove(handle)
            return
        }
        if (id in pausedIds) {
            handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
            handle.pause()
            persistState(id, pausedStates[id] ?: "PAUSED")
        } else {
            persistState(id, "DOWNLOADING", name)
        }
        publishSnapshots()
    }

    private fun captureTorrentFinished(alert: TorrentAlert<*>) {
        val handle = alert.handle()
        val id = runCatching { recordsByPath[File(handle.savePath()).absolutePath] }.getOrNull()
        if (id != null && !preferences.torrentSeedingEnabled()) {
            runCatching {
                handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
                handle.pause()
            }
            worker.execute {
                val completedStatus = if (handle.isValid) handle.status(true) else null
                if (completedStatus != null) {
                    store.updateProgress(id, completedStatus.totalWanted(), completedStatus.totalWantedDone())
                }
                pausedIds += id
                pausedStates[id] = "COMPLETED"
                persistState(id, "COMPLETED")
                if (handle.isValid) runCatching {
                    handle.saveResumeData(TorrentHandle.SAVE_INFO_DICT)
                }
                publishCompleted(id)
                publishSnapshots()
            }
        } else {
            worker.execute {
                if (id != null) publishCompleted(id)
                publishSnapshots()
            }
        }
    }

    private fun captureMetadataSave(alert: TorrentAlert<*>) {
        val handle = alert.handle()
        worker.execute {
            if (handle.isValid) runCatching { handle.saveResumeData(TorrentHandle.SAVE_INFO_DICT) }
        }
    }

    private fun persistResumeData(alert: SaveResumeDataAlert) {
        val handle = alert.handle()
        val id = recordsByPath[File(handle.savePath()).absolutePath] ?: return
        runCatching {
            val params = alert.params()
            val resumeBytes = AddTorrentParams.writeResumeDataBuf(params)
            val torrentBytes = Vectors.byte_vector2bytes(
                libtorrent.write_torrent_file_buf_ex(params.swig())
            )
            worker.execute {
                runCatching { store.saveNativeState(id, torrentBytes, resumeBytes) }
            }
        }
    }

    private fun persistState(id: String, state: String, name: String? = null) {
        val normalizedName = name?.takeIf(String::isNotBlank)
        if (persistedStates[id] != state || (normalizedName != null && persistedNames[id] != normalizedName)) {
            store.update(id, state, normalizedName)
            persistedStates[id] = state
            if (normalizedName != null) persistedNames[id] = normalizedName
        }
    }

    private fun publishSnapshots() {
        handles.forEach { (id, handle) ->
            if (!handle.isValid) return@forEach
            runCatching {
                val status = handle.status(true)
                if ((status.isSeeding() || status.isFinished()) && status.progress() >= 1f) {
                    publishCompleted(id)
                }
                if (status.isSeeding()) {
                    enforceSeedingPolicy(id, handle, status)
                } else if (
                    status.isFinished() &&
                    !preferences.torrentSeedingEnabled() &&
                    id !in pausedIds
                ) {
                    handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
                    handle.pause()
                    pausedIds += id
                    pausedStates[id] = "COMPLETED"
                    persistState(id, "COMPLETED")
                }

                val paused = id in pausedIds
                if (paused) store.updateProgress(id, status.totalWanted(), status.totalWantedDone())
                val snapshot = TorrentSnapshot(
                    id = id,
                    name = status.name(),
                    state = status.state().name,
                    progress = status.progress().coerceIn(0f, 1f),
                    totalBytes = status.totalWanted(),
                    downloadedBytes = status.totalWantedDone(),
                    uploadedBytes = status.allTimeUpload(),
                    downloadBytesPerSecond = status.downloadPayloadRate(),
                    uploadBytesPerSecond = status.uploadPayloadRate(),
                    isPaused = paused
                )
                latestSnapshots[id] = snapshot
                if (!paused) persistState(id, status.state().name, status.name())
                listener?.onChanged(snapshot)
            }
        }
        stopSessionIfIdle()
    }

    private fun stopSessionIfIdle() {
        if (!started || hasActiveTransfers() || pendingRemovalDeletePayload.isNotEmpty()) return
        runCatching { session.stop() }
        started = false
        handles.clear()
        recordsByPath.clear()
        pausedIds.clear()
        pausedStates.clear()
        persistedStates.clear()
        persistedNames.clear()
        latestSnapshots.clear()
        pendingRemovalDeletePayload.clear()
    }

    private fun publishCompleted(id: String) {
        val record = store.records().firstOrNull { it.id == id } ?: return
        if (record.publishedAtMillis > 0L || id in publicationFailedIds || !publishingIds.add(id)) return
        publicationExecutor.execute {
            try {
                publisher.publish(
                    store.stagingDirectory(record),
                    record.name,
                    record.destinationTree?.let(Uri::parse)
                )
                store.markPublished(id)
            } catch (error: Exception) {
                publicationFailedIds += id
            } finally {
                publishingIds -= id
            }
        }
    }

    private fun enforceSeedingPolicy(
        id: String,
        handle: TorrentHandle,
        status: TorrentStatus
    ) {
        if (id in pausedIds) return

        if (!preferences.torrentSeedingEnabled()) {
            handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
            handle.pause()
            pausedIds += id
            pausedStates[id] = "COMPLETED"
            persistState(id, "COMPLETED")
            return
        }

        val record = store.records().firstOrNull { it.id == id } ?: return
        val now = System.currentTimeMillis()
        val seedStartedAt = record.seedingStartedAtMillis.takeIf { it > 0L } ?: now
        val uploadedAtStart = if (record.seedingStartedAtMillis > 0L) {
            record.uploadedBytesAtSeedStart
        } else {
            status.allTimeUpload().also {
                store.update(
                    id,
                    "SEEDING",
                    seedingStartedAtMillis = seedStartedAt,
                    uploadedBytesAtSeedStart = it
                )
            }
        }

        val uploadedSinceSeedStart =
            (status.allTimeUpload() - uploadedAtStart).coerceAtLeast(0L)
        val ratio = uploadedSinceSeedStart.toDouble() /
            status.totalWantedDone().coerceAtLeast(1L).toDouble()
        val timeReached = preferences.torrentSeedTimeEnabled() &&
            now - seedStartedAt >= preferences.torrentSeedTimeLimitMinutes() * 60_000L
        val ratioReached = preferences.torrentSeedRatioEnabled() &&
            ratio >= preferences.torrentSeedRatioLimit()

        if (timeReached || ratioReached) {
            handle.unsetFlags(TorrentFlags.AUTO_MANAGED)
            handle.pause()
            pausedIds += id
            pausedStates[id] = "COMPLETED"
            persistState(id, "COMPLETED")
        } else {
            persistState(id, "SEEDING")
        }
    }

    private companion object {
        const val RESUME_SNAPSHOT_DEBOUNCE_MS = 15_000L
    }
}
