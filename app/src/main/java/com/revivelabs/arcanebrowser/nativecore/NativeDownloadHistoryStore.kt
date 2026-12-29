package com.revivelabs.caspianbrowser.nativecore

import android.content.Context
import android.util.AtomicFile
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRecord
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

internal data class NativeDownloadHistoryEntry(
    val record: BrowserDownloadRecord,
    val displayName: String
)

/**
 * Atomic per-record metadata for normal-profile native downloads.
 * Authentication material and private-session records are never accepted.
 */
internal class NativeDownloadHistoryStore(context: Context) {
    private val directory = File(
        context.applicationContext.filesDir,
        "downloads/native-download-history"
    )

    fun save(record: BrowserDownloadRecord, displayName: String) {
        val profileId = record.profileId ?: return
        if (record.isPrivate || profileId.startsWith(PRIVATE_PROFILE_PREFIX)) return
        require(record.id.isNotBlank() && record.id.length <= 128)
        require(profileId.isNotBlank() && profileId.length <= 64)
        if (!directory.isDirectory && !directory.mkdirs()) {
            throw IllegalStateException("Native download history directory is unavailable")
        }
        val value = JSONObject().apply {
            put("id", record.id)
            put("profileId", profileId)
            put("url", record.url)
            put("filePath", record.filePath)
            put("mimeType", record.mimeType)
            put("receivedBytes", record.receivedBytes)
            put("totalBytes", record.totalBytes)
            put("state", record.state)
            put("interruptionReason", record.interruptionReason)
            put("canResume", record.canResume)
            put("isPaused", record.isPaused)
            put("startTimeMillis", record.startTimeMillis)
            put("endTimeMillis", record.endTimeMillis)
            put("displayName", displayName)
        }.toString()
        val atomicFile = AtomicFile(fileFor(record.id))
        var stream: FileOutputStream? = null
        try {
            stream = atomicFile.startWrite()
            stream.write(value.toByteArray(Charsets.UTF_8))
            atomicFile.finishWrite(stream)
        } catch (error: Throwable) {
            if (stream != null) atomicFile.failWrite(stream)
            throw error
        }
    }

    fun loadAll(): List<NativeDownloadHistoryEntry> =
        directory.listFiles { file -> file.isFile && file.extension == "json" }
            .orEmpty()
            .mapNotNull { file ->
                runCatching {
                    val value = JSONObject(
                        AtomicFile(file).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() }
                    )
                    val id = value.getString("id")
                    val profileId = value.getString("profileId")
                    require(id.isNotBlank() && id.length <= 128)
                    require(profileId.isNotBlank() && profileId.length <= 64)
                    require(!profileId.startsWith(PRIVATE_PROFILE_PREFIX))
                    require(file.name == fileFor(id).name)
                    val storedState = value.optString("state", "INTERRUPTED")
                    val restoredState = storedState
                        .takeIf { it == "COMPLETE" || it == "CANCELED" } ?: "INTERRUPTED"
                    val record = BrowserDownloadRecord(
                        id = id,
                        profileId = profileId,
                        isPrivate = false,
                        url = value.getString("url"),
                        filePath = value.getString("filePath"),
                        mimeType = value.optString("mimeType", "application/octet-stream"),
                        receivedBytes = value.optLong("receivedBytes", 0L),
                        totalBytes = value.optLong("totalBytes", -1L),
                        state = restoredState,
                        interruptionReason = value.optInt("interruptionReason", 0),
                        canResume = restoredState == "INTERRUPTED",
                        isPaused = false,
                        startTimeMillis = value.optLong("startTimeMillis", 0L),
                        endTimeMillis = value.optLong("endTimeMillis", 0L)
                    )
                    NativeDownloadHistoryEntry(
                        record,
                        value.optString("displayName")
                            .ifBlank { record.filePath.substringAfterLast('/') }
                    )
                }.getOrElse {
                    AtomicFile(file).delete()
                    null
                }
            }

    fun remove(operationId: String) {
        AtomicFile(fileFor(operationId)).delete()
    }

    fun removeProfile(profileId: String) {
        loadAll().filter { it.record.profileId == profileId }
            .forEach { remove(it.record.id) }
    }

    private fun fileFor(operationId: String) = File(directory, "${key(operationId)}.json")

    private fun key(operationId: String): String {
        require(operationId.isNotBlank())
        return MessageDigest.getInstance("SHA-256")
            .digest(operationId.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val PRIVATE_PROFILE_PREFIX = "private_"
    }
}
