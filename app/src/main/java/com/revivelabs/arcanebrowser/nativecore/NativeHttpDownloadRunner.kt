package com.revivelabs.arcanebrowser.nativecore

import com.revivelabs.arcanebrowser.engine.api.BrowserCookieHeaderProvider
import com.revivelabs.arcanebrowser.settings.BrowserPreferences
import com.revivelabs.arcanebrowser.settings.DownloadAcceleration
import java.io.File
import java.util.concurrent.ExecutorService

internal data class NativeHttpDownloadRunResult(
    val bytesWritten: Long,
    val totalBytes: Long,
    val mimeType: String?,
    val finalUrl: String
)

/** Selects the approved HTTP strategy and falls back only when Range is unsupported or unsafe. */
internal class NativeHttpDownloadRunner(
    preferences: BrowserPreferences,
    requestExecutor: NativeHttpRequestExecutor,
    segmentExecutor: ExecutorService
) {
    private val acceleration = preferences::downloadAcceleration
    private val segmentSize = preferences::httpSegmentSizeBytes
    private val concurrency = preferences::httpSegmentConcurrency
    private val singleStream = NativeHttpDownloadWorker(requestExecutor)
    private val segmented = NativeHttpSegmentedDownloadWorker(requestExecutor, segmentExecutor)

    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeHttpDownloadRunResult {
        if (acceleration() == DownloadAcceleration.OFF) {
            return singleStream.download(control, url, cookieProvider, destination, onProgress)
                .toNativeResult()
        }

        val ranged = segmented.download(
            control = control,
            url = url,
            cookieProvider = cookieProvider,
            destination = destination,
            segmentSizeBytes = segmentSize(),
            maxConcurrency = concurrency(),
            onProgress = onProgress
        )
        if (ranged != null) {
            return NativeHttpDownloadRunResult(
                ranged.bytesWritten,
                ranged.totalBytes,
                ranged.mimeType,
                ranged.finalUrl
            )
        }
        return singleStream.download(control, url, cookieProvider, destination, onProgress)
            .toNativeResult()
    }

    private fun NativeHttpDownloadResult.toNativeResult() =
        NativeHttpDownloadRunResult(bytesWritten, totalBytes, mimeType, finalUrl)
}
