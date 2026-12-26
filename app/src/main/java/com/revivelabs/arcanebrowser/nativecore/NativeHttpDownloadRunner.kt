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
    val finalUrl: String,
    val isPaused: Boolean = false,
    val checkpointSaved: Boolean = false
)

/** Selects the approved HTTP strategy and falls back only when Range is unsupported or unsafe. */
internal class NativeHttpDownloadRunner(
    preferences: BrowserPreferences,
    requestExecutor: NativeHttpRequestExecutor,
    segmentExecutor: ExecutorService,
    checkpointStore: NativeHttpCheckpointStore
) {
    private val acceleration = preferences::downloadAcceleration
    private val segmentSize = preferences::httpSegmentSizeBytes
    private val concurrency = preferences::httpSegmentConcurrency
    private val checkpoints = checkpointStore
    private val singleStream = NativeHttpDownloadWorker(requestExecutor, checkpointStore)
    private val segmented = NativeHttpSegmentedDownloadWorker(requestExecutor, segmentExecutor)

    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        expectedMimeType: String? = null,
        isPrivate: Boolean = false,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeHttpDownloadRunResult {
        // A durable single-stream checkpoint must resume with its matching
        // validator/range protocol even if the user changed acceleration since pausing.
        if (acceleration() == DownloadAcceleration.OFF ||
            checkpoints.load(control.profileId, control.operationId, isPrivate) != null
        ) {
            return singleStream.download(control, url, cookieProvider, destination, expectedMimeType, isPrivate, onProgress)
                .toNativeResult()
        }

        val ranged = try { segmented.download(
            control = control,
            url = url,
            cookieProvider = cookieProvider,
            destination = destination,
            segmentSizeBytes = segmentSize(),
            maxConcurrency = concurrency(),
            onProgress = onProgress
        ) } catch (paused: NativeHttpPauseException) {
            return NativeHttpDownloadRunResult(0L, -1L, null, url, isPaused = true)
        }
        if (ranged != null) {
            return NativeHttpDownloadRunResult(
                ranged.bytesWritten,
                ranged.totalBytes,
                ranged.mimeType,
                ranged.finalUrl
            )
        }
        return singleStream.download(control, url, cookieProvider, destination, expectedMimeType, isPrivate, onProgress)
            .toNativeResult()
    }

    private fun NativeHttpDownloadResult.toNativeResult() =
        NativeHttpDownloadRunResult(bytesWritten, totalBytes, mimeType, finalUrl, isPaused, checkpointSaved)
}
