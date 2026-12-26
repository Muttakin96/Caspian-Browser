package com.revivelabs.arcanebrowser.nativecore

import android.content.Context
import android.content.SharedPreferences
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRecord
import org.json.JSONObject

internal data class NativeDownloadHistoryEntry(
    val record: BrowserDownloadRecord,
    val displayName: String
)

/**
 * Durable metadata for normal-profile native downloads.
 * Authentication material and private-session records are never accepted.
 */
internal class NativeDownloadHistoryStore(context: Context) {
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences("native_download_history", Context.MODE_PRIVATE)

    fun save(record: BrowserDownloadRecord, displayName: String) {
        val profileId = record.profileId ?: return
        if (record.isPrivate || profileId.startsWith(PRIVATE_PROFILE_PREFIX)) return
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
        }
        preferences.edit().putString(RECORD_PREFIX + record.id, value.toString()).apply()
    }

    fun loadAll(): List<NativeDownloadHistoryEntry> =
        preferences.all.entries.mapNotNull { (key, raw) ->
            if (!key.startsWith(RECORD_PREFIX) || raw !is String) return@mapNotNull null
            runCatching {
                val value = JSONObject(raw)
                val profileId = value.getString("profileId")
                require(profileId.isNotBlank() && !profileId.startsWith(PRIVATE_PROFILE_PREFIX))
                val storedState = value.optString("state", "INTERRUPTED")
                val restoredState = storedState
                    .takeIf { it == "COMPLETE" || it == "CANCELED" } ?: "INTERRUPTED"
                val record = BrowserDownloadRecord(
                    id = value.getString("id"),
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
                    value.optString("displayName").ifBlank { record.filePath.substringAfterLast('/') }
                )
            }.getOrNull()
        }

    fun remove(operationId: String) {
        preferences.edit().remove(RECORD_PREFIX + operationId).apply()
    }

    fun removeProfile(profileId: String) {
        val editor = preferences.edit()
        preferences.all.keys
            .filter { key ->
                key.startsWith(RECORD_PREFIX) &&
                    runCatching {
                        JSONObject(preferences.getString(key, null).orEmpty())
                            .optString("profileId") == profileId
                    }.getOrDefault(false)
            }
            .forEach(editor::remove)
        editor.apply()
    }

    private companion object {
        const val RECORD_PREFIX = "native_record_"
        const val PRIVATE_PROFILE_PREFIX = "private_"
    }
}
