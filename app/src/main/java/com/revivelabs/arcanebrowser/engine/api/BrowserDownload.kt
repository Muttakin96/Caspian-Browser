package com.revivelabs.arcanebrowser.engine.api

/** Engine-neutral request raised before a website download starts. */
data class BrowserDownloadRequest(
    val id: Int,
    val url: String,
    val suggestedName: String,
    val mimeType: String,
    private val allowAction: (String) -> Unit,
    private val cancelAction: () -> Unit
) {
    fun allow(destinationPath: String) = allowAction(destinationPath)
    fun cancel() = cancelAction()
}

/** Snapshot of a download after the engine has accepted it. */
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
    val isInterrupted: Boolean,
    val interruptionReason: Int
)
