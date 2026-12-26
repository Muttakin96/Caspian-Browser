package com.revivelabs.arcanebrowser.nativecore

import android.os.SystemClock
import com.revivelabs.arcanebrowser.engine.api.BrowserCookieHeaderProvider
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Future
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal data class NativeDownloadResult(
    val stagingPath: String,
    val receivedBytes: Long,
    val totalBytes: Long,
    val finalUrl: String,
    val mimeType: String
)

/**
 * Single-stream native HTTP transfer primitive. It writes to a sibling .part file
 * and publishes the staging path only after a complete, flushed response.
 *
 * This is deliberately not wired into BrowserDownloadCoordinator yet: that
 * integration must add native records and preserve its existing UI/lifecycle contract.
 */
internal class NativeDownloadTransfer(
    private val executor: ExecutorService
) {
    fun start(
        profileId: String?,
        isPrivate: Boolean,
        url: String,
        suggestedName: String,
        mimeType: String,
        cookieProvider: BrowserCookieHeaderProvider,
        stagingPath: String,
        listener: Listener
    ): Task {
        val operationProfile = profileId ?: PRIVATE_PROFILE_ID
        val operationId = UUID.randomUUID().toString()
        val task = Task(operationProfile, operationId)
        val future = executor.submit {
            task.run(
                url,
                mimeType,
                cookieProvider,
                stagingPath,
                listener
            )
        }
        task.attach(future)
        return task
    }

    internal interface Listener {
        fun onProgress(receivedBytes: Long, totalBytes: Long)
        fun onFinished(result: Result<NativeDownloadResult>)
    }

    inner class Task internal constructor(
        private val profileId: String,
        private val operationId: String
    ) {
        private val cancelled = AtomicBoolean(false)
        private val response = AtomicReference<NativeHttpResponse?>()
        private val future = AtomicReference<Future<*>?>()

        internal fun attach(value: Future<*>) {
            future.set(value)
            if (cancelled.get()) value.cancel(true)
        }

        fun cancel() {
            if (!cancelled.compareAndSet(false, true)) return
            runCatching { NativeCoreBridge.cancelHttp(profileId, operationId) }
            response.get()?.cancel()
            future.get()?.cancel(true)
        }

        internal fun run(
            url: String,
            mimeType: String,
            cookieProvider: BrowserCookieHeaderProvider,
            stagingPath: String,
            listener: Listener
        ) {
            val destination = File(stagingPath)
            val partial = File("$stagingPath.part")
            var result: Result<NativeDownloadResult>
            try {
                check(!cancelled.get()) { "Download cancelled" }
                destination.parentFile?.let { parent ->
                    check(parent.exists() || parent.mkdirs()) { "Could not create download directory" }
                }
                check(!destination.exists() && !partial.exists()) { "Download staging path already exists" }

                val opened = NativeHttpRequestExecutor().open(
                    profileId = profileId,
                    operationId = operationId,
                    initialUrl = url,
                    cookieProvider = cookieProvider,
                    isCancelled = { cancelled.get() || Thread.currentThread().isInterrupted }
                )
                response.set(opened)
                opened.use { http ->
                    check(!cancelled.get()) { "Download cancelled" }
                    check(http.statusCode == HTTP_OK) {
                        "Native download returned HTTP ${http.statusCode}"
                    }
                    val contentEncoding = http.header("content-encoding")
                    val totalBytes = if (
                        contentEncoding.isNullOrBlank() || contentEncoding.equals("identity", true)
                    ) http.header("content-length")?.toLongOrNull()?.takeIf { it >= 0L } ?: -1L else -1L
                    val responseMime = http.header("content-type")
                        ?.substringBefore(';')
                        ?.trim()
                        ?.takeIf(String::isNotBlank)
                        ?: mimeType

                    var receivedBytes = 0L
                    var lastProgressAt = 0L
                    BufferedOutputStream(FileOutputStream(partial)).use { output ->
                        while (true) {
                            check(!cancelled.get() && !Thread.currentThread().isInterrupted) {
                                "Download cancelled"
                            }
                            val chunk = http.readNextChunk() ?: break
                            output.write(chunk)
                            receivedBytes += chunk.size
                            val now = SystemClock.elapsedRealtime()
                            if (now - lastProgressAt >= PROGRESS_INTERVAL_MS) {
                                lastProgressAt = now
                                runCatching { listener.onProgress(receivedBytes, totalBytes) }
                            }
                        }
                        check(!cancelled.get()) { "Download cancelled" }
                        output.flush()
                    }
                    FileOutputStream(partial, true).use { it.fd.sync() }
                    check(!cancelled.get()) { "Download cancelled" }
                    check(partial.renameTo(destination)) { "Could not finalize download staging file" }
                    result = Result.success(
                        NativeDownloadResult(
                            stagingPath = destination.absolutePath,
                            receivedBytes = receivedBytes,
                            totalBytes = totalBytes,
                            finalUrl = http.finalUrl,
                            mimeType = responseMime
                        )
                    )
                }
            } catch (error: Throwable) {
                partial.delete()
                result = Result.failure(
                    if (cancelled.get() && error !is CancellationException) {
                        CancellationException("Download cancelled")
                    } else error
                )
            } finally {
                response.set(null)
            }
            runCatching { listener.onFinished(result) }
        }
    }

    private companion object {
        const val PRIVATE_PROFILE_ID = "private"
        const val HTTP_OK = 200
        const val PROGRESS_INTERVAL_MS = 250L
    }
}
