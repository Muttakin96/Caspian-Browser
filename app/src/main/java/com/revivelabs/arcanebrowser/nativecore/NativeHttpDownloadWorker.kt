package com.revivelabs.arcanebrowser.nativecore

import com.revivelabs.arcanebrowser.engine.api.BrowserCookieHeaderProvider
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicBoolean

/** Cancellation state shared by the transfer owner and its worker thread. */
internal class NativeHttpDownloadControl(
    val profileId: String,
    val operationId: String
) {
    private val cancelled = AtomicBoolean(false)
    private val responses = java.util.concurrent.ConcurrentHashMap<String, NativeHttpResponse>()
    private val activeOperations = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    fun isCancelled(): Boolean = cancelled.get()

    fun cancel() {
        if (!cancelled.compareAndSet(false, true)) return
        responses.values.forEach { it.cancel() }
        activeOperations.forEach { id ->
            runCatching { NativeCoreBridge.cancelHttp(profileId, id) }
        }
    }

    internal fun registerOperation(id: String) {
        activeOperations += id
        if (cancelled.get()) runCatching { NativeCoreBridge.cancelHttp(profileId, id) }
    }

    internal fun finishOperation(id: String) {
        activeOperations -= id
    }

    internal fun cancelOperations(ids: Collection<String>) {
        ids.forEach { id ->
            responses[id]?.cancel()
            if (id in activeOperations) {
                runCatching { NativeCoreBridge.cancelHttp(profileId, id) }
            }
        }
    }

    internal fun childOperationId(suffix: String): String =
        "$operationId-$suffix".also {
            require(it.length <= MAX_OPERATION_ID_LENGTH) {
                "Native download operation identifier is too long"
            }
        }

    private companion object {
        const val MAX_OPERATION_ID_LENGTH = 128
    }

    internal fun attach(id: String, value: NativeHttpResponse) {
        responses[id] = value
        if (cancelled.get()) value.cancel()
    }

    internal fun detach(id: String, value: NativeHttpResponse) {
        responses.remove(id, value)
    }
}

internal data class NativeHttpDownloadResult(
    val bytesWritten: Long,
    val totalBytes: Long,
    val mimeType: String?,
    val finalUrl: String
)

/**
 * Safe single-stream baseline. The caller owns the executor, staging path,
 * record lifecycle and publication; this worker owns only one HTTP transfer.
 */
internal class NativeHttpDownloadWorker(
    private val requestExecutor: NativeHttpRequestExecutor = NativeHttpRequestExecutor()
) {
    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeHttpDownloadResult {
        require(!destination.exists()) { "Download staging destination already exists" }
        val parent = checkNotNull(destination.parentFile) { "Download staging directory is unavailable" }
        check(parent.isDirectory || parent.mkdirs()) { "Download staging directory could not be created" }

        val temporary = File.createTempFile("arc", ".part", parent)
        var response: NativeHttpResponse? = null
        try {
            checkActive(control)
            control.registerOperation(control.operationId)
            response = requestExecutor.open(
                profileId = control.profileId,
                operationId = control.operationId,
                initialUrl = url,
                cookieProvider = cookieProvider,
                isCancelled = control::isCancelled
            )
            control.attach(control.operationId, response)

            checkActive(control)
            check(response.statusCode == HTTP_OK) {
                "Native download requires HTTP 200; received ${response.statusCode}"
            }
            val contentEncoding = response.header("content-encoding")
            check(contentEncoding.isNullOrBlank() || contentEncoding.equals("identity", true)) {
                "Encoded HTTP responses are not supported by the native download path"
            }
            val totalBytes = response.header("content-length")
                ?.toLongOrNull()
                ?.takeIf { it >= 0L } ?: UNKNOWN_LENGTH
            val mimeType = response.header("content-type")?.substringBefore(';')?.trim()

            var receivedBytes = 0L
            var lastProgressAt = 0L
            FileOutputStream(temporary).use { output ->
                while (true) {
                    checkActive(control)
                    val chunk = response.readNextChunk() ?: break
                    if (chunk.isEmpty()) continue
                    output.write(chunk)
                    receivedBytes += chunk.size
                    val now = System.nanoTime()
                    if (now - lastProgressAt >= PROGRESS_INTERVAL_NANOS) {
                        runCatching { onProgress(receivedBytes, totalBytes) }
                        lastProgressAt = now
                    }
                }
                output.fd.sync()
            }

            checkActive(control)
            check(totalBytes == UNKNOWN_LENGTH || receivedBytes == totalBytes) {
                "Downloaded byte count does not match Content-Length"
            }
            check(!destination.exists()) { "Download staging destination was created concurrently" }
            check(temporary.renameTo(destination)) { "Completed download could not be moved into staging" }
            runCatching { onProgress(receivedBytes, totalBytes) }
            return NativeHttpDownloadResult(receivedBytes, totalBytes, mimeType, response.finalUrl)
        } catch (error: Throwable) {
            if (control.isCancelled()) throw CancellationException("Download cancelled").also {
                it.initCause(error)
            }
            throw error
        } finally {
            response?.let {
                control.detach(control.operationId, it)
                it.close()
            }
            control.finishOperation(control.operationId)
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun checkActive(control: NativeHttpDownloadControl) {
        if (control.isCancelled() || Thread.currentThread().isInterrupted) {
            throw CancellationException("Download cancelled")
        }
    }

    private companion object {
        const val HTTP_OK = 200
        const val UNKNOWN_LENGTH = -1L
        const val PROGRESS_INTERVAL_NANOS = 250_000_000L
    }
}
