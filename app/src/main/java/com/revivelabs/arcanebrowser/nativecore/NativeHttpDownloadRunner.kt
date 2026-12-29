package com.revivelabs.caspianbrowser.nativecore

import com.revivelabs.caspianbrowser.engine.api.BrowserCookieHeaderProvider
import com.revivelabs.caspianbrowser.settings.BrowserPreferences
import com.revivelabs.caspianbrowser.settings.DownloadAcceleration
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
    private val segmented = NativeHttpSegmentedDownloadWorker(requestExecutor, segmentExecutor, checkpointStore)

    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        expectedMimeType: String? = null,
        isPrivate: Boolean = false,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeHttpDownloadRunResult {
        val checkpoint = checkpoints.load(control.profileId, control.operationId, isPrivate)
        if (checkpoint?.transferMode == "single" ||
            (checkpoint == null && acceleration() == DownloadAcceleration.OFF)
        ) {
            return singleStream.download(
                control, url, cookieProvider, destination, expectedMimeType, isPrivate, onProgress
            ).toNativeResult()
        }

        val effectiveSegmentSize = checkpoint?.segmentSizeBytes ?: segmentSize()
        val ranged = try {
            segmented.download(
                control = control,
                url = url,
                cookieProvider = cookieProvider,
                destination = destination,
                segmentSizeBytes = effectiveSegmentSize,
                maxConcurrency = concurrency(),
                expectedMimeType = checkpoint?.mimeType ?: expectedMimeType,
                isPrivate = isPrivate,
                onProgress = onProgress
            )
        } catch (_: NativeHttpPauseException) {
            return NativeHttpDownloadRunResult(
                0L, -1L, checkpoint?.mimeType ?: expectedMimeType, url, isPaused = true
            )
        }
        if (ranged != null) {
            return NativeHttpDownloadRunResult(
                ranged.bytesWritten,
                ranged.totalBytes,
                ranged.mimeType,
                ranged.finalUrl,
                ranged.isPaused,
                ranged.checkpointSaved
            )
        }
        return singleStream.download(
            control, url, cookieProvider, destination, expectedMimeType, isPrivate, onProgress
        ).toNativeResult()
    }

    private fun NativeHttpDownloadResult.toNativeResult() =
        NativeHttpDownloadRunResult(bytesWritten, totalBytes, mimeType, finalUrl, isPaused, checkpointSaved)
}
