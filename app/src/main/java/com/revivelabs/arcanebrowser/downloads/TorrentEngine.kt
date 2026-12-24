package com.revivelabs.arcanebrowser.downloads

import org.libtorrent4j.AlertListener
import org.libtorrent4j.SessionManager
import org.libtorrent4j.TorrentFlags
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.TorrentStatus
import org.libtorrent4j.alerts.AddTorrentAlert
import org.libtorrent4j.alerts.Alert
import org.libtorrent4j.alerts.AlertType
import org.libtorrent4j.alerts.StateUpdateAlert
import org.libtorrent4j.swig.torrent_flags_t
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

data class TorrentSnapshot(
    val id: String,
    val name: String,
    val state: TorrentStatus.State,
    val progress: Float,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val uploadedBytes: Long,
    val downloadBytesPerSecond: Int,
    val uploadBytesPerSecond: Int,
    val isPaused: Boolean
)

/**
 * Owns one native libtorrent session. All session mutations run on its worker.
 * Alert callbacks only publish snapshots; UI code must not call native handles.
 */
class TorrentEngine(
    private val store: TorrentStore,
    private val worker: ExecutorService = Executors.newSingleThreadExecutor { task ->
        Thread(task, "ArcaneTorrentEngine").apply { isDaemon = true }
    }
) {
    fun interface Listener {
        fun onChanged(snapshot: TorrentSnapshot)
    }

    private val session = SessionManager()
    private val handles = LinkedHashMap<String, TorrentHandle>()
    private val recordsByPath = HashMap<String, String>()
    private val pausedIds = HashSet<String>()
    private val persistedStates = HashMap<String, String>()
    @Volatile private var started = false
    @Volatile private var listener: Listener? = null

    private val alerts = object : AlertListener {
        override fun types(): IntArray = intArrayOf(
            AlertType.ADD_TORRENT.swig(),
            AlertType.STATE_UPDATE.swig(),
            AlertType.TORRENT_FINISHED.swig(),
            AlertType.METADATA_RECEIVED.swig(),
            AlertType.METADATA_FAILED.swig()
        )

        override fun alert(alert: Alert<*>) {
            when (alert.type()) {
                AlertType.ADD_TORRENT -> onTorrentAdded(alert as AddTorrentAlert)
                AlertType.STATE_UPDATE -> publishSnapshots()
                AlertType.TORRENT_FINISHED,
                AlertType.METADATA_RECEIVED,
                AlertType.METADATA_FAILED -> publishSnapshots()
                else -> Unit
            }
        }
    }

    fun setListener(value: Listener?) {
        listener = value
        if (value != null) worker.execute { publishSnapshots() }
    }

    fun start() {
        worker.execute {
            if (started) return@execute
            session.start()
            session.addListener(alerts)
            started = true
            store.records().forEach(::queueAdd)
        }
    }

    fun add(recordId: String) {
        worker.execute {
            if (!started) {
                session.start()
                session.addListener(alerts)
                started = true
            }
            val record = store.records().firstOrNull { it.id == recordId } ?: return@execute
            queueAdd(record)
        }
    }

    fun pause(recordId: String) {
        worker.execute {
            handles[recordId]?.takeIf(TorrentHandle::isValid)?.pause()
            pausedIds += recordId
            persistState(recordId, "PAUSED")
            publishSnapshots()
        }
    }

    fun resume(recordId: String) {
        worker.execute {
            handles[recordId]?.takeIf(TorrentHandle::isValid)?.resume()
            pausedIds -= recordId
            persistState(recordId, "DOWNLOADING")
            publishSnapshots()
        }
    }

    fun remove(recordId: String, deletePayload: Boolean) {
        worker.execute {
            handles.remove(recordId)?.takeIf(TorrentHandle::isValid)?.let { session.remove(it) }
            pausedIds -= recordId
            persistedStates.remove(recordId)
            recordsByPath.entries.removeAll { it.value == recordId }
            store.remove(recordId, deletePayload)
            publishSnapshots()
        }
    }

    private fun queueAdd(record: TorrentRecord) {
        val staging = store.stagingDirectory(record)
        recordsByPath[staging.absolutePath] = record.id
        try {
            when (record.sourceType) {
                TorrentSourceType.MAGNET -> session.download(
                    record.source,
                    staging,
                    torrent_flags_t()
                )
                TorrentSourceType.TORRENT_FILE -> {
                    val metadata = record.metadataPath?.let(::File)
                        ?: throw IllegalStateException("Torrent metadata is missing")
                    session.download(TorrentInfo(metadata), staging)
                }
            }
            persistState(record.id, "ADDING")
        } catch (error: Exception) {
            recordsByPath.remove(staging.absolutePath)
            store.update(record.id, "ERROR")
        }
    }

    private fun onTorrentAdded(alert: AddTorrentAlert) {
        val params = alert.params()
        val id = recordsByPath[File(params.getSavePath()).absolutePath] ?: return
        val handle = alert.handle()
        if (!handle.isValid) {
            persistState(id, "ERROR")
            return
        }
        handles[id] = handle
        persistState(id, "DOWNLOADING", params.name().takeIf(String::isNotBlank))
        publishSnapshots()
    }

    private fun persistState(id: String, state: String, name: String? = null) {\n        if (persistedStates[id] != state || name != null) {\n            store.update(id, state, name)\n            persistedStates[id] = state\n        }\n    }\n\n    private fun publishSnapshots() {
        val target = listener ?: return
        handles.forEach { (id, handle) ->
            if (!handle.isValid) return@forEach
            runCatching {
                val status = handle.status(true)
                val snapshot = TorrentSnapshot(
                    id = id,
                    name = status.name(),
                    state = status.state(),
                    progress = status.progress().coerceIn(0f, 1f),
                    totalBytes = status.totalWanted(),
                    downloadedBytes = status.totalWantedDone(),
                    uploadedBytes = status.allTimeUpload(),
                    downloadBytesPerSecond = status.downloadPayloadRate(),
                    uploadBytesPerSecond = status.uploadPayloadRate()
                )
                store.update(id, status.state().name, name = status.name())
                target.onChanged(snapshot)
            }
        }
    }
}
