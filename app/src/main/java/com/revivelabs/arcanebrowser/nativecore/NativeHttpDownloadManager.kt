package com.revivelabs.arcanebrowser.nativecore

import android.content.Context
import com.revivelabs.arcanebrowser.engine.api.BrowserCookieHeaderProvider
import com.revivelabs.arcanebrowser.settings.BrowserPreferences
import java.io.File
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Future
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Process-scoped owner for native regular-download work.
 *
 * The coordinator owns records, destination consent and publication. This class
 * owns only bounded worker execution and active pause/cancel controls.
 */
internal class NativeHttpDownloadManager(
    context: Context,
    preferences: BrowserPreferences
) {
    private val checkpointStore = NativeHttpCheckpointStore(
        File(context.applicationContext.filesDir, "downloads")
    )
    private val segmentExecutor = ThreadPoolExecutor(
        SEGMENT_THREADS,
        SEGMENT_THREADS,
        30L,
        TimeUnit.SECONDS,
        ArrayBlockingQueue(SEGMENT_QUEUE_CAPACITY),
        { task -> Thread(task, "ArcaneHttpSegment").apply { isDaemon = true } },
        ThreadPoolExecutor.AbortPolicy()
    )
    private val transferExecutor = ThreadPoolExecutor(
        TRANSFER_THREADS,
        TRANSFER_THREADS,
        30L,
        TimeUnit.SECONDS,
        ArrayBlockingQueue(TRANSFER_QUEUE_CAPACITY),
        { task -> Thread(task, "ArcaneHttpDownload").apply { isDaemon = true } },
        ThreadPoolExecutor.AbortPolicy()
    )
    private val runner = NativeHttpDownloadRunner(
        preferences,
        NativeHttpRequestExecutor(),
        segmentExecutor,
        checkpointStore
    )
    private val controls = ConcurrentHashMap<String, NativeHttpDownloadControl>()
    private val tasks = ConcurrentHashMap<String, Future<*>>()

    fun start(
        profileId: String,
        operationId: String,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        isPrivate: Boolean,
        onProgress: (Long, Long) -> Unit,
        onFinished: (Result<NativeHttpDownloadRunResult>) -> Unit
    ): Boolean {
        val control = NativeHttpDownloadControl(profileId, operationId)
        if (controls.putIfAbsent(operationId, control) != null) return false
        return try {
            val task = transferExecutor.submit {
                val result = runCatching {
                    runner.download(
                        control,
                        url,
                        cookieProvider,
                        destination,
                        isPrivate,
                        onProgress
                    )
                }
                tasks.remove(operationId)
                controls.remove(operationId, control)
                onFinished(result)
            }
            tasks[operationId] = task
            true
        } catch (_: java.util.concurrent.RejectedExecutionException) {
            controls.remove(operationId, control)
            false
        }
    }

    fun control(operationId: String, pause: Boolean): Boolean {
        val active = controls[operationId] ?: return false
        if (pause) active.requestPause() else active.cancel()
        return true
    }

    fun clearPrivateContext() {
        controls.values.filter { it.profileId.startsWith(PRIVATE_PROFILE_PREFIX) }
            .forEach(NativeHttpDownloadControl::cancel)
        checkpointStore.clearPrivateContext()
    }

    companion object {
        const val PRIVATE_PROFILE_PREFIX = "private_"
        private const val TRANSFER_THREADS = 2
        private const val TRANSFER_QUEUE_CAPACITY = 8
        private const val SEGMENT_THREADS = 6
        private const val SEGMENT_QUEUE_CAPACITY = 24
    }
}
