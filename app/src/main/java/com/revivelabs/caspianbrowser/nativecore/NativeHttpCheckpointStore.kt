package com.revivelabs.caspianbrowser.nativecore

import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.security.MessageDigest

internal data class NativeHttpCompletedRange(
    val start: Long,
    val endInclusive: Long
)

internal data class NativeHttpCheckpoint(
    val profileId: String,
    val operationId: String,
    val isPrivate: Boolean,
    val sourceUrl: String,
    val finalUrl: String,
    val stagingPath: String,
    val totalBytes: Long,
    val contentEncoding: String,
    val validatorHeader: String,
    val validatorValue: String,
    val transferMode: String,
    val segmentSizeBytes: Long,
    val completedRanges: List<NativeHttpCompletedRange>,
    val mimeType: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Stores only validator-backed transfer metadata. Cookie headers, authorization
 * data and response bodies are deliberately outside this model.
 *
 * Normal-profile checkpoints use AtomicFile and survive process death. Private
 * checkpoints remain in memory and are discarded with the private context.
 */
internal class NativeHttpCheckpointStore(directory: File) {
    private val checkpointDirectory = directory.resolve("native-http-checkpoints")
    private val privateCheckpoints = LinkedHashMap<String, NativeHttpCheckpoint>()

    @Synchronized
    fun save(checkpoint: NativeHttpCheckpoint) {
        validate(checkpoint)
        val key = key(checkpoint.profileId, checkpoint.operationId)
        if (checkpoint.isPrivate) {
            privateCheckpoints[key] = checkpoint
            return
        }

        if (!checkpointDirectory.isDirectory && !checkpointDirectory.mkdirs()) {
            throw IllegalStateException("Download checkpoint directory is unavailable")
        }
        val atomicFile = AtomicFile(fileFor(key))
        var stream: FileOutputStream? = null
        try {
            stream = atomicFile.startWrite()
            stream.write(encode(checkpoint).toByteArray(Charsets.UTF_8))
            atomicFile.finishWrite(stream)
        } catch (error: Throwable) {
            if (stream != null) atomicFile.failWrite(stream)
            throw error
        }
    }

    @Synchronized
    fun load(profileId: String, operationId: String, isPrivate: Boolean = false): NativeHttpCheckpoint? {
        val key = key(profileId, operationId)
        if (isPrivate) return privateCheckpoints[key]
        val file = fileFor(key)
        if (!file.exists()) return null
        if (file.length() !in 1L..MAX_CHECKPOINT_FILE_BYTES) {
            AtomicFile(file).delete()
            return null
        }
        return runCatching {
            decode(AtomicFile(file).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() })
                .also {
                    require(!it.isPrivate && it.profileId == profileId && it.operationId == operationId)
                    validate(it)
                }
        }.getOrElse {
            AtomicFile(file).delete()
            null
        }
    }

    @Synchronized
    fun loadAllNormal(): List<NativeHttpCheckpoint> =
        checkpointDirectory.listFiles { file -> file.isFile && file.extension == "json" }
            .orEmpty()
            .take(MAX_CHECKPOINT_FILES)
            .mapNotNull { file ->
                runCatching {
                    require(file.length() in 1L..MAX_CHECKPOINT_FILE_BYTES)
                    decode(AtomicFile(file).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() })
                        .also {
                            require(!it.isPrivate)
                            require(file.name == fileFor(key(it.profileId, it.operationId)).name)
                            validate(it)
                        }
                }.getOrElse {
                    AtomicFile(file).delete()
                    null
                }
            }

    @Synchronized
    fun remove(profileId: String, operationId: String, isPrivate: Boolean = false) {
        val key = key(profileId, operationId)
        if (isPrivate) privateCheckpoints.remove(key)
        else AtomicFile(fileFor(key)).delete()
    }

    @Synchronized
    fun removeProfile(profileId: String) {
        loadAllNormal().filter { it.profileId == profileId }
            .forEach { remove(it.profileId, it.operationId) }
    }

    @Synchronized
    fun clearPrivateContext() {
        privateCheckpoints.clear()
    }

    private fun validate(checkpoint: NativeHttpCheckpoint) {
        require(checkpoint.profileId.isNotBlank() && checkpoint.profileId.length <= 64)
        require(checkpoint.operationId.isNotBlank() && checkpoint.operationId.length <= 128)
        require(checkpoint.totalBytes > 0L)
        require(checkpoint.stagingPath.isNotBlank())
        require(checkpoint.contentEncoding.equals("identity", true))
        require(checkpoint.transferMode == MODE_SINGLE || checkpoint.transferMode == MODE_SEGMENTED)
        require(checkpoint.segmentSizeBytes >= 0L)
        require(checkpoint.validatorHeader.equals("etag", true) ||
            checkpoint.validatorHeader.equals("last-modified", true))
        require(checkpoint.validatorValue.isNotBlank())
        if (checkpoint.validatorHeader.equals("etag", true)) {
            require(!checkpoint.validatorValue.trimStart().startsWith("W/", true))
        }
        require(checkpoint.contentUrlsAreSafe())
        require(checkpoint.completedRanges.size <= MAX_COMPLETED_RANGES)
        var previousEnd = -1L
        checkpoint.completedRanges.forEach { range ->
            require(range.start >= 0L && range.endInclusive >= range.start)
            require(range.endInclusive < checkpoint.totalBytes)
            require(range.start > previousEnd)
            previousEnd = range.endInclusive
        }
        if (checkpoint.transferMode == MODE_SINGLE) {
            require(checkpoint.segmentSizeBytes == 0L)
            require(checkpoint.completedRanges.size <= 1)
            checkpoint.completedRanges.firstOrNull()?.let { require(it.start == 0L) }
        } else {
            require(checkpoint.segmentSizeBytes in MIN_SEGMENT_SIZE..MAX_SEGMENT_SIZE)
        }
    }

    private fun NativeHttpCheckpoint.contentUrlsAreSafe(): Boolean =
        safeHttpUrl(sourceUrl) && safeHttpUrl(finalUrl)

    private fun safeHttpUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        (uri.scheme.equals("http", true) || uri.scheme.equals("https", true)) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null
    }.getOrDefault(false)

    private fun encode(checkpoint: NativeHttpCheckpoint): String =
        JSONObject().apply {
            put("version", FORMAT_VERSION)
            put("profileId", checkpoint.profileId)
            put("operationId", checkpoint.operationId)
            put("isPrivate", false)
            put("sourceUrl", checkpoint.sourceUrl)
            put("finalUrl", checkpoint.finalUrl)
            put("stagingPath", checkpoint.stagingPath)
            put("totalBytes", checkpoint.totalBytes)
            put("contentEncoding", checkpoint.contentEncoding.lowercase())
            put("validatorHeader", checkpoint.validatorHeader.lowercase())
            put("validatorValue", checkpoint.validatorValue)
            put("transferMode", checkpoint.transferMode)
            put("segmentSizeBytes", checkpoint.segmentSizeBytes)
            put("updatedAtMillis", checkpoint.updatedAtMillis)
            put("mimeType", checkpoint.mimeType ?: JSONObject.NULL)
            put("completedRanges", JSONArray().apply {
                checkpoint.completedRanges.forEach { range ->
                    put(JSONObject().put("start", range.start).put("end", range.endInclusive))
                }
            })
        }.toString()

    private fun decode(value: String): NativeHttpCheckpoint {
        val json = JSONObject(value)
        require(json.getInt("version") == FORMAT_VERSION)
        val ranges = json.getJSONArray("completedRanges")
        return NativeHttpCheckpoint(
            profileId = json.getString("profileId"),
            operationId = json.getString("operationId"),
            isPrivate = json.optBoolean("isPrivate", false),
            sourceUrl = json.getString("sourceUrl"),
            finalUrl = json.getString("finalUrl"),
            stagingPath = json.getString("stagingPath"),
            totalBytes = json.getLong("totalBytes"),
            contentEncoding = json.getString("contentEncoding"),
            validatorHeader = json.getString("validatorHeader"),
            validatorValue = json.getString("validatorValue"),
            transferMode = json.getString("transferMode"),
            segmentSizeBytes = json.getLong("segmentSizeBytes"),
            completedRanges = (0 until ranges.length()).map { index ->
                val range = ranges.getJSONObject(index)
                NativeHttpCompletedRange(range.getLong("start"), range.getLong("end"))
            },
            mimeType = if (json.has("mimeType") && !json.isNull("mimeType")) {
                json.getString("mimeType")
            } else null,
            updatedAtMillis = json.optLong("updatedAtMillis", 0L)
        )
    }

    private fun key(profileId: String, operationId: String): String {
        require(profileId.isNotBlank() && operationId.isNotBlank())
        val bytes = "$profileId\u0000$operationId".toByteArray(Charsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    private fun fileFor(key: String) = File(checkpointDirectory, "$key.json")

    private companion object {
        const val FORMAT_VERSION = 1
        const val MODE_SINGLE = "single"
        const val MODE_SEGMENTED = "segmented"
        const val MIN_SEGMENT_SIZE = 1L * 1024L * 1024L
        const val MAX_SEGMENT_SIZE = 16L * 1024L * 1024L
        const val MAX_CHECKPOINT_FILE_BYTES = 1024L * 1024L
        const val MAX_COMPLETED_RANGES = 4096
        const val MAX_CHECKPOINT_FILES = 512
    }
}
