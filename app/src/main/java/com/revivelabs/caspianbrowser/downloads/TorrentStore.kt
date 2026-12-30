package com.revivelabs.caspianbrowser.downloads

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

enum class TorrentSourceType { MAGNET, TORRENT_FILE }

data class TorrentRecord(
    val id: String,
    val sourceType: TorrentSourceType,
    val source: String,
    val name: String,
    val stagingPath: String,
    val metadataPath: String?,
    val resumeDataPath: String,
    val destinationTree: String?,
    val state: String,
    val addedAtMillis: Long,
    val seedingStartedAtMillis: Long,
    val uploadedBytesAtSeedStart: Long,
    val publishedAtMillis: Long,
    val totalBytes: Long,
    val downloadedBytes: Long
)

/**
 * Durable app-owned torrent metadata and private staging paths.
 * Native libtorrent handles are deliberately not persisted here.
 */
class TorrentStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("caspian_torrents", Context.MODE_PRIVATE)
    @Volatile private var cachedRecords: List<TorrentRecord>? = null
    private val root = File(
        appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: appContext.filesDir,
        ".caspian-torrents"
    ).apply {
        if (!exists() && !mkdirs()) throw IllegalStateException("Could not create torrent storage")
    }

    @Synchronized
    fun records(): List<TorrentRecord> = readRecords().sortedByDescending(TorrentRecord::addedAtMillis)

    @Synchronized
    @Throws(IOException::class)
    fun addMagnet(uri: String): TorrentRecord {
        val normalized = uri.trim()
        require(normalized.length <= MAX_MAGNET_URI_LENGTH) { "Magnet URI is too long" }
        require(normalized.startsWith("magnet:?", ignoreCase = true)) { "Invalid magnet URI" }
        require(normalized.substringAfter('?', "").split('&').any {
            it.startsWith("xt=", ignoreCase = true) &&
                (it.contains("urn:btih:", ignoreCase = true) ||
                    it.contains("urn:btmh:", ignoreCase = true))
        }) { "Magnet URI has no supported exact topic" }
        require(normalized.none { it.isISOControl() }) { "Magnet URI contains invalid characters" }
        val id = UUID.randomUUID().toString()
        val directory = createTorrentDirectory(id)
        val payload = createPayloadDirectory(directory)
        return TorrentRecord(
            id = id,
            sourceType = TorrentSourceType.MAGNET,
            source = normalized,
            name = magnetDisplayName(normalized) ?: "Magnet download",
            stagingPath = payload.absolutePath,
            metadataPath = null,
            resumeDataPath = File(directory, "resume.dat").absolutePath,
            destinationTree = null,
            state = "QUEUED",
            addedAtMillis = System.currentTimeMillis(),
            seedingStartedAtMillis = 0L,
            uploadedBytesAtSeedStart = 0L,
            publishedAtMillis = 0L,
            totalBytes = 0L,
            downloadedBytes = 0L
        ).also(::put)
    }

    @Synchronized
    @Throws(IOException::class)
    fun importTorrentFile(uri: Uri, displayName: String?): TorrentRecord {
        val id = UUID.randomUUID().toString()
        val resolvedDisplayName = displayName ?: appContext.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        val directory = createTorrentDirectory(id)
        val payload = createPayloadDirectory(directory)
        val metadata = File(directory, "metadata.torrent")
        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Could not open torrent file")
            input.use { source ->
                metadata.outputStream().use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var copied = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        copied += count
                        if (copied > MAX_TORRENT_METADATA_BYTES) {
                            throw IOException("Torrent metadata exceeds the 8 MiB limit")
                        }
                        output.write(buffer, 0, count)
                    }
                }
            }
            if (metadata.length() == 0L) throw IOException("Torrent file is empty")
        } catch (error: Exception) {
            directory.deleteRecursively()
            if (error is IOException) throw error
            throw IOException("Could not import torrent file", error)
        }
        return TorrentRecord(
            id = id,
            sourceType = TorrentSourceType.TORRENT_FILE,
            source = "",
            name = resolvedDisplayName?.substringAfterLast('/')?.substringAfterLast('\\')
                ?.substringBeforeLast('.')
                ?.takeIf(String::isNotBlank) ?: "Torrent",
            stagingPath = payload.absolutePath,
            metadataPath = metadata.absolutePath,
            resumeDataPath = File(directory, "resume.dat").absolutePath,
            destinationTree = null,
            state = "QUEUED",
            addedAtMillis = System.currentTimeMillis(),
            seedingStartedAtMillis = 0L,
            uploadedBytesAtSeedStart = 0L,
            publishedAtMillis = 0L,
            totalBytes = 0L,
            downloadedBytes = 0L
        ).also(::put)
    }

    @Synchronized
    fun setDestinationTree(id: String, uri: Uri?) {
        val record = find(id) ?: return
        val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        if (uri != null && uri.toString() != record.destinationTree) {
            appContext.contentResolver.takePersistableUriPermission(uri, flags)
        }
        record.destinationTree?.takeIf { it != uri?.toString() }?.let { previous ->
            runCatching {
                appContext.contentResolver.releasePersistableUriPermission(Uri.parse(previous), flags)
            }
        }
        put(record.copy(destinationTree = uri?.toString(), publishedAtMillis = 0L))
    }

    @Synchronized
    @Throws(IOException::class)
    fun saveNativeState(id: String, metadataBytes: ByteArray, resumeBytes: ByteArray) {
        val record = find(id) ?: throw IOException("Torrent record no longer exists")
        val payload = File(record.stagingPath).canonicalFile
        val directory = payload.parentFile
        if (payload.name != "payload" || directory?.parentFile != root.canonicalFile) {
            throw IOException("Invalid torrent storage path")
        }
        val metadata = File(directory, "metadata.torrent")
        val resume = File(record.resumeDataPath).canonicalFile
        if (resume.parentFile != directory.canonicalFile) {
            throw IOException("Invalid resume-data path")
        }
        writeAtomically(metadata, metadataBytes)
        writeAtomically(resume, resumeBytes)
        put(record.copy(metadataPath = metadata.absolutePath))
    }

    private fun writeAtomically(target: File, bytes: ByteArray) {
        val temporary = File(target.parentFile, target.name + ".tmp")
        FileOutputStream(temporary).use { output ->
            output.write(bytes)
            output.fd.sync()
        }
        if (!temporary.renameTo(target)) {
            temporary.delete()
            throw IOException("Could not save " + target.name)
        }
    }

    @Synchronized
    fun updateProgress(id: String, totalBytes: Long, downloadedBytes: Long) {
        val record = find(id) ?: return
        val normalizedTotal = totalBytes.coerceAtLeast(0L)
        val resolvedTotal = normalizedTotal.takeIf { it > 0L } ?: record.totalBytes
        val resolvedDownloaded = if (normalizedTotal > 0L) {
            downloadedBytes.coerceIn(0L, normalizedTotal)
        } else record.downloadedBytes
        if (record.totalBytes == resolvedTotal && record.downloadedBytes == resolvedDownloaded) return
        put(record.copy(
            totalBytes = resolvedTotal,
            downloadedBytes = resolvedDownloaded
        ))
    }

    @Synchronized
    fun markPublished(id: String) {
        val record = find(id) ?: return
        put(record.copy(publishedAtMillis = System.currentTimeMillis()))
    }

    @Synchronized
    fun update(
        id: String,
        state: String,
        name: String? = null,
        seedingStartedAtMillis: Long? = null,
        uploadedBytesAtSeedStart: Long? = null
    ) {
        val record = find(id) ?: return
        put(record.copy(
            state = state,
            name = name ?: record.name,
            seedingStartedAtMillis = seedingStartedAtMillis ?: record.seedingStartedAtMillis,
            uploadedBytesAtSeedStart = uploadedBytesAtSeedStart ?: record.uploadedBytesAtSeedStart
        ))
    }

    @Synchronized
    fun remove(id: String, deletePayload: Boolean): Boolean {
        val record = find(id) ?: return false
        val remaining = readRecords().filterNot { it.id == id }
        if (!preferences.edit().putString(KEY_RECORDS, encode(remaining)).commit()) return false
        cachedRecords = remaining
        runCatching {
            val payload = File(record.stagingPath).canonicalFile
            val directory = payload.parentFile
            if (payload.name == "payload" && directory?.parentFile == root.canonicalFile) {
                if (deletePayload) directory.deleteRecursively()
                else {
                    File(record.resumeDataPath).delete()
                    record.metadataPath?.let(::File)?.delete()
                }
            }
        }
        record.destinationTree?.let { value ->
            runCatching {
                appContext.contentResolver.releasePersistableUriPermission(
                    Uri.parse(value),
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
        }
        return true
    }

    fun stagingDirectory(record: TorrentRecord): File =
        File(record.stagingPath).canonicalFile.also {
            require(
                it.name == "payload" &&
                    it.parentFile?.parentFile == root.canonicalFile
            ) { "Invalid torrent staging path" }
        }

    private fun createTorrentDirectory(id: String): File =
        File(root, id).also {
            if (!it.mkdirs()) throw IOException("Could not create torrent staging directory")
        }

    private fun createPayloadDirectory(parent: File): File =
        File(parent, "payload").also {
            if (!it.mkdirs()) throw IOException("Could not create torrent payload directory")
        }

    private fun find(id: String): TorrentRecord? = readRecords().firstOrNull { it.id == id }

    private fun put(record: TorrentRecord) {
        val records = readRecords().filterNot { it.id == record.id } + record
        check(preferences.edit().putString(KEY_RECORDS, encode(records)).commit()) {
            "Could not persist torrent record"
        }
        cachedRecords = records
    }

    private fun readRecords(): List<TorrentRecord> {
        cachedRecords?.let { return it }
        val array = runCatching {
            JSONArray(preferences.getString(KEY_RECORDS, "[]"))
        }.getOrElse {
            emptyList<TorrentRecord>().also { cachedRecords = it }
            return cachedRecords.orEmpty()
        }
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching { decode(item) }.getOrNull()?.let(::add)
            }
        }.also { cachedRecords = it }
    }

    private fun encode(records: List<TorrentRecord>): String = JSONArray().apply {
        records.forEach { record ->
            put(JSONObject().apply {
                put("id", record.id)
                put("sourceType", record.sourceType.name)
                put("source", record.source)
                put("name", record.name)
                put("stagingPath", record.stagingPath)
                put("metadataPath", record.metadataPath)
                put("resumeDataPath", record.resumeDataPath)
                put("destinationTree", record.destinationTree)
                put("state", record.state)
                put("addedAtMillis", record.addedAtMillis)
                put("seedingStartedAtMillis", record.seedingStartedAtMillis)
                put("uploadedBytesAtSeedStart", record.uploadedBytesAtSeedStart)
                put("publishedAtMillis", record.publishedAtMillis)
                put("totalBytes", record.totalBytes)
                put("downloadedBytes", record.downloadedBytes)
            })
        }
    }.toString()

    private fun decode(item: JSONObject) = TorrentRecord(
        id = item.getString("id"),
        sourceType = TorrentSourceType.valueOf(item.getString("sourceType")),
        source = item.optString("source"),
        name = item.optString("name", "Torrent"),
        stagingPath = item.getString("stagingPath"),
        metadataPath = nullableString(item, "metadataPath"),
        resumeDataPath = item.getString("resumeDataPath"),
        destinationTree = nullableString(item, "destinationTree"),
        state = item.optString("state", "QUEUED"),
        addedAtMillis = item.optLong("addedAtMillis"),
        seedingStartedAtMillis = item.optLong("seedingStartedAtMillis"),
        uploadedBytesAtSeedStart = item.optLong("uploadedBytesAtSeedStart"),
        publishedAtMillis = item.optLong("publishedAtMillis"),
        totalBytes = item.optLong("totalBytes"),
        downloadedBytes = item.optLong("downloadedBytes")
    )

    private fun nullableString(item: JSONObject, key: String): String? {
        val value = item.opt(key) ?: return null
        if (value == JSONObject.NULL) return null
        return value.toString().takeIf(String::isNotBlank)
    }

    private fun magnetDisplayName(uri: String): String? =
        Regex("(?:^|&)dn=([^&]+)", RegexOption.IGNORE_CASE).find(uri.substringAfter('?'))
            ?.groupValues?.getOrNull(1)?.replace('+', ' ')

    private companion object {
        const val KEY_RECORDS = "records_json"
        const val MAX_MAGNET_URI_LENGTH = 8 * 1024
        const val MAX_TORRENT_METADATA_BYTES = 8L * 1024L * 1024L
    }
}
