package com.revivelabs.arcanebrowser.nativecore

import com.revivelabs.arcanebrowser.engine.api.BrowserCookieHeaderProvider
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.Callable
import java.util.concurrent.CancellationException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.ExecutorService
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

internal data class NativeRangeDownloadResult(
    val bytesWritten: Long,
    val totalBytes: Long,
    val mimeType: String?,
    val finalUrl: String
)

/**
 * Validator-backed segmented HTTP transfer. Returns null when the server does
 * not prove that byte ranges are safe; callers must then use the single-stream
 * worker. Transport failures and cancellation are not silently retried here.
 */
internal class NativeHttpSegmentedDownloadWorker(
    private val requestExecutor: NativeHttpRequestExecutor,
    private val segmentExecutor: ExecutorService
) {
    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        segmentSizeBytes: Long,
        maxConcurrency: Int,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeRangeDownloadResult? {
        require(segmentSizeBytes in MIN_SEGMENT_SIZE..MAX_SEGMENT_SIZE)
        require(maxConcurrency in 1..MAX_CONCURRENCY)
        require(!destination.exists()) { "Download staging destination already exists" }
        val parent = checkNotNull(destination.parentFile) { "Download staging directory is unavailable" }
        check(parent.isDirectory || parent.mkdirs()) { "Download staging directory could not be created" }

        val probe = probe(control, url, cookieProvider) ?: return null
        val segmentCount = ((probe.totalBytes - 1L) / segmentSizeBytes + 1L)
        if (segmentCount > MAX_SEGMENTS) return null

        val temporary = File.createTempFile("arc", ".part", parent)
        val attemptCancelled = AtomicBoolean(false)
        val received = AtomicLong(0L)
        val lastProgressAt = AtomicLong(0L)
        val segmentCountInt = segmentCount.toInt()
        val operationIds = (0 until segmentCountInt).map { control.childOperationId("seg-$it") }

        try {
            RandomAccessFile(temporary, "rw").use { file ->
                file.setLength(probe.totalBytes)
                val channel = file.channel
                var first = 0
                while (first < segmentCountInt) {
                    checkActive(control, attemptCancelled)
                    val endExclusive = minOf(first + maxConcurrency, segmentCountInt)
                    val batchIds = operationIds.subList(first, endExclusive)
                    val completed = CountDownLatch(batchIds.size)
                    val futures = batchIds.mapIndexed { offset, operationId ->
                        val index = first + offset
                        val started = AtomicBoolean(false)
                        val counted = AtomicBoolean(false)
                        fun markCompleted() {
                            if (counted.compareAndSet(false, true)) completed.countDown()
                        }
                        object : FutureTask<Unit>(Callable {
                            downloadSegment(
                                control = control,
                                operationId = operationId,
                                index = index,
                                probe = probe,
                                segmentSizeBytes = segmentSizeBytes,
                                cookieProvider = cookieProvider,
                                channel = channel,
                                received = received,
                                lastProgressAt = lastProgressAt,
                                attemptCancelled = attemptCancelled,
                                onProgress = onProgress
                            )
                            Unit
                        }) {
                            override fun run() {
                                started.set(true)
                                try {
                                    super.run()
                                } finally {
                                    markCompleted()
                                }
                            }

                            override fun done() {
                                if (!started.get()) markCompleted()
                            }
                        }
                    }
                    try {
                        futures.forEach(segmentExecutor::execute)
                        futures.forEach { it.get() }
                    } catch (error: Throwable) {
                        attemptCancelled.set(true)
                        control.cancelOperations(batchIds)
                        futures.forEach { it.cancel(true) }
                        awaitCompletion(completed)
                        if (control.isPauseRequested()) throw NativeHttpPauseException()
                        val cause = if (error is ExecutionException) error.cause ?: error else error
                        if (cause is RangeNotSafeException) return null
                        if (cause is InterruptedException) {
                            Thread.currentThread().interrupt()
                            throw CancellationException("Segmented download interrupted")
                        }
                        if (cause is CancellationException) throw cause
                        throw IllegalStateException("Segmented download failed", cause)
                    }
                    first = endExclusive
                }
                checkActive(control, attemptCancelled)
                channel.force(true)
            }

            checkActive(control, attemptCancelled)
            check(!destination.exists()) { "Download staging destination was created concurrently" }
            check(temporary.renameTo(destination)) { "Completed segmented download could not be moved into staging" }
            runCatching { onProgress(probe.totalBytes, probe.totalBytes) }
            return NativeRangeDownloadResult(
                bytesWritten = probe.totalBytes,
                totalBytes = probe.totalBytes,
                mimeType = probe.mimeType,
                finalUrl = probe.finalUrl
            )
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun probe(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider
    ): Probe? {
        val operationId = control.childOperationId("probe")
        control.registerOperation(operationId)
        var response: NativeHttpResponse? = null
        try {
            checkActive(control, AtomicBoolean(false))
            response = requestExecutor.open(
                profileId = control.profileId,
                operationId = operationId,
                initialUrl = url,
                cookieProvider = cookieProvider,
                rangeHeader = "bytes=0-0",
                isCancelled = control::isStopped
            )
            control.attach(operationId, response)
            if (response.statusCode != HTTP_PARTIAL_CONTENT) return null
            if (!response.header("accept-ranges").equals("bytes", true)) return null
            if (!isIdentityEncoding(response)) return null
            val contentRange = parseContentRange(response.header("content-range")) ?: return null
            if (contentRange.start != 0L || contentRange.end != 0L || contentRange.total <= 0L) return null
            if (response.header("content-length")?.toLongOrNull()?.let { it != 1L } == true) return null

            val etag = response.header("etag")?.takeIf { it.isNotBlank() && !it.trimStart().startsWith("W/", true) }
            val lastModified = response.header("last-modified")?.takeIf(String::isNotBlank)
            val validator = when {
                etag != null -> Validator("etag", etag)
                lastModified != null -> Validator("last-modified", lastModified)
                else -> return null
            }

            val firstChunk = response.readNextChunk() ?: return null
            if (firstChunk.size != 1 || response.readNextChunk() != null) return null
            return Probe(
                totalBytes = contentRange.total,
                finalUrl = response.finalUrl,
                mimeType = response.header("content-type")?.substringBefore(';')?.trim(),
                validator = validator
            )
        } catch (error: Throwable) {
            if (control.isPauseRequested()) throw NativeHttpPauseException()
            throw error
        } finally {
            response?.let {
                control.detach(operationId, it)
                it.close()
            }
            control.finishOperation(operationId)
        }
    }

    private fun downloadSegment(
        control: NativeHttpDownloadControl,
        operationId: String,
        index: Int,
        probe: Probe,
        segmentSizeBytes: Long,
        cookieProvider: BrowserCookieHeaderProvider,
        channel: FileChannel,
        received: AtomicLong,
        lastProgressAt: AtomicLong,
        attemptCancelled: AtomicBoolean,
        onProgress: (Long, Long) -> Unit
    ) {
        checkActive(control, attemptCancelled)
        control.registerOperation(operationId)
        var response: NativeHttpResponse? = null
        try {
            checkActive(control, attemptCancelled)
            val start = index.toLong() * segmentSizeBytes
            val expectedBytes = minOf(segmentSizeBytes, probe.totalBytes - start)
            val end = start + expectedBytes - 1L
            response = requestExecutor.open(
                profileId = control.profileId,
                operationId = operationId,
                initialUrl = probe.finalUrl,
                cookieProvider = cookieProvider,
                rangeHeader = "bytes=$start-$end",
                ifRange = probe.validator.value,
                isCancelled = { control.isStopped() || attemptCancelled.get() }
            )
            control.attach(operationId, response)

            if (response.statusCode != HTTP_PARTIAL_CONTENT) throw RangeNotSafeException()
            if (response.finalUrl != probe.finalUrl) throw RangeNotSafeException()
            if (!isIdentityEncoding(response)) throw RangeNotSafeException()
            val range = parseContentRange(response.header("content-range")) ?: throw RangeNotSafeException()
            if (range.start != start || range.end != end || range.total != probe.totalBytes) {
                throw RangeNotSafeException()
            }
            if (response.header(probe.validator.headerName) != probe.validator.value) {
                throw RangeNotSafeException()
            }
            if (response.header("content-length")?.toLongOrNull()?.let { it != expectedBytes } == true) {
                throw RangeNotSafeException()
            }

            var segmentBytes = 0L
            while (true) {
                checkActive(control, attemptCancelled)
                val chunk = response.readNextChunk() ?: break
                if (chunk.isEmpty()) continue
                if (segmentBytes + chunk.size > expectedBytes) throw RangeNotSafeException()
                val buffer = ByteBuffer.wrap(chunk)
                var position = start + segmentBytes
                while (buffer.hasRemaining()) {
                    val written = channel.write(buffer, position)
                    if (written <= 0) {
                        Thread.yield()
                    } else {
                        position += written
                    }
                }
                segmentBytes += chunk.size
                val current = received.addAndGet(chunk.size.toLong())
                val now = System.nanoTime()
                val previous = lastProgressAt.get()
                if (now - previous >= PROGRESS_INTERVAL_NANOS &&
                    lastProgressAt.compareAndSet(previous, now)
                ) {
                    runCatching { onProgress(current, probe.totalBytes) }
                }
            }
            if (segmentBytes != expectedBytes) throw RangeNotSafeException()
        } finally {
            response?.let {
                control.detach(operationId, it)
                it.close()
            }
            control.finishOperation(operationId)
        }
    }

    private fun isIdentityEncoding(response: NativeHttpResponse): Boolean {
        val encoding = response.header("content-encoding")
        return encoding.isNullOrBlank() || encoding.equals("identity", true)
    }

    private fun parseContentRange(value: String?): ContentRange? {
        val match = CONTENT_RANGE.matchEntire(value?.trim().orEmpty()) ?: return null
        val start = match.groupValues[1].toLongOrNull() ?: return null
        val end = match.groupValues[2].toLongOrNull() ?: return null
        val total = match.groupValues[3].toLongOrNull() ?: return null
        if (start < 0L || end < start || total <= end) return null
        return ContentRange(start, end, total)
    }

    private fun awaitCompletion(latch: CountDownLatch) {
        var interrupted = false
        while (true) {
            try {
                latch.await()
                break
            } catch (_: InterruptedException) {
                interrupted = true
            }
        }
        if (interrupted) Thread.currentThread().interrupt()
    }

    private fun checkActive(control: NativeHttpDownloadControl, attemptCancelled: AtomicBoolean) {
        if (control.isCancelled() || attemptCancelled.get() || Thread.currentThread().isInterrupted) {
            throw CancellationException("Download cancelled")
        }
        if (control.isPauseRequested()) throw NativeHttpPauseException()
    }

    private data class Probe(
        val totalBytes: Long,
        val finalUrl: String,
        val mimeType: String?,
        val validator: Validator
    )

    private data class Validator(val headerName: String, val value: String)
    private data class ContentRange(val start: Long, val end: Long, val total: Long)
    private class RangeNotSafeException : Exception()

    private companion object {
        const val HTTP_PARTIAL_CONTENT = 206
        const val MIN_SEGMENT_SIZE = 1L * 1024L * 1024L
        const val MAX_SEGMENT_SIZE = 16L * 1024L * 1024L
        const val MAX_CONCURRENCY = 6
        const val MAX_SEGMENTS = 4096L
        const val PROGRESS_INTERVAL_NANOS = 250_000_000L
        val CONTENT_RANGE = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$", RegexOption.IGNORE_CASE)
    }
}
