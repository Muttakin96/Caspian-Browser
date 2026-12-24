package com.revivelabs.arcanebrowser.engine.api

/** Engine-neutral request raised before a website download starts. */
data class BrowserDownloadRequest(
    val id: Int,
    val url: String,
    val suggestedName: String,
    val mimeType: String,
    private val allowAction: (String?) -> Unit,
    private val cancelAction: () -> Unit
) {
    /** A null path lets the engine use its own app-private Downloads directory. */
    fun allow(destinationPath: String? = null) = allowAction(destinationPath)
    fun cancel() = cancelAction()
}

/** Snapshot of an allowed browser download. */
data class BrowserDownloadUpdate(
    val id: Int,
    val url: String,
    val fileName: String,
    val mimeType: String,
    val destinationPath: String,
    val receivedBytes: Long,
    val totalBytes: Long,
    val percentComplete: Int,
    val isComplete: Boolean,
    val isCanceled: Boolean,
    val isPaused: Boolean,
    val isInterrupted: Boolean,
    val currentSpeedBytesPerSecond: Long,
    val interruptionReason: String
)

/** Profile-owned download state, including entries restored after process restart. */
data class BrowserDownloadRecord(
    val id: String,
    val profileId: String?,
    val isPrivate: Boolean,
    val url: String,
    val filePath: String,
    val mimeType: String,
    val receivedBytes: Long,
    val totalBytes: Long,
    val state: String,
    val interruptionReason: Int,
    val canResume: Boolean,
    val isPaused: Boolean,
    val startTimeMillis: Long,
    val endTimeMillis: Long
)

fun interface BrowserDownloadObserver {
    fun onDownloadChanged(record: BrowserDownloadRecord)
}

fun interface BrowserDownloadSubscription {
    fun close()
}

enum class BrowserDownloadAction {
    PAUSE,
    RESUME,
    CANCEL,
    REMOVE
}
