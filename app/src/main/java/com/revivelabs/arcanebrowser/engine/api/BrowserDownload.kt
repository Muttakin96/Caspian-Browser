package com.revivelabs.caspianbrowser.engine.api

/** Supplies cookies scoped to one URL from the originating browser profile. */
fun interface BrowserCookieHeaderProvider {
    fun getCookieHeader(url: String, callback: (String?) -> Unit)
}

/** Engine-neutral request raised before a website download starts. */
data class BrowserDownloadRequest(
    val tabId: String,
    val profileId: String?,
    val isPrivate: Boolean,
    val cookieHeaderProvider: BrowserCookieHeaderProvider,
    val url: String,
    val suggestedName: String,
    val mimeType: String,
    val method: String = "GET",
    private val allowAction: (String?) -> Unit,
    private val cancelAction: () -> Unit
) {
    /** A null path lets the engine use its own app-private Downloads directory. */
    fun allow(destinationPath: String? = null) = allowAction(destinationPath)
    fun cancel() = cancelAction()
}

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
