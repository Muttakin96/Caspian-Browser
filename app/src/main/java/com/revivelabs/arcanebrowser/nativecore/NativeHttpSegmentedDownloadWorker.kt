package com.revivelabs.caspianbrowser.nativecore

import com.revivelabs.caspianbrowser.engine.api.BrowserCookieHeaderProvider
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.Callable
import java.util.concurrent.CancellationException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.FutureTask
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

internal data class NativeRangeDownloadResult(
    val bytesWritten: Long,
    val totalBytes: Long,
    val mimeType: String?,
    val finalUrl: String,
    val isPaused: Boolean = false,
    val checkpointSaved: Boolean = false
)

/**
 * Validator-backed segmented transfer with durable completed-range checkpoints.
 * Returns null only when Range semantics are unsupported or inconsistent.
 */
internal class NativeHttpSegmentedDownloadWorker(
    private val requestExecutor: NativeHttpRequestExecutor,
    private val segmentExecutor: ExecutorService,
    private val checkpointStore: NativeHttpCheckpointStore
) {
    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        segmentSizeBytes: Long,
        maxConcurrency: Int,
        expectedMimeType: String? = null,
        isPrivate: Boolean = false,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeRangeDownloadResult? {
        require(segmentSizeBytes in MIN_SEGMENT_SIZE..MAX_SEGMENT_SIZE)
        require(maxConcurrency in 1..MAX_CONCURRENCY)
        require(!destination.exists()) { "Download staging destination already exists" }
        val parent = checkNotNull(destination.parentFile) { "Download staging directory is unavailable" }
        check(parent.isDirectory || parent.mkdirs()) { "Download staging directory could not be created" }

        val temporary = File(destination.absolutePath + PART_SUFFIX)
        var checkpoint = checkpointStore.load(control.profileId, control.operationId, isPrivate)
        var probe: Probe
        if (checkpoint != null) {
            if (!isValidCheckpoint(checkpoint, url, temporary, segmentSizeBytes)) {
                checkpointStore.remove(control.profileId, control.operationId, isPrivate)
                temporary.delete()
                return null
            }
            probe = Probe(
                totalBytes = checkpoint.totalBytes,
                finalUrl = checkpoint.finalUrl,
                mimeType = checkpoint.mimeType ?: expectedMimeType,
                validator = Validator(checkpoint.validatorHeader, checkpoint.validatorValue)
            )
        } else {
            probe = fetchProbe(control, url, cookieProvider, expectedMimeType) ?: return null
            if (probe.totalBytes <= 0L) return null
            val count = segmentCount(probe.totalBytes, segmentSizeBytes)
            if (count > MAX_SEGMENTS) return null
            RandomAccessFile(temporary, "rw").use { file ->
                file.setLength(probe.totalBytes)
                file.channel.force(true)
            }
            val initialCheckpoint = createCheckpoint(
                control, url, temporary, probe, segmentSizeBytes, emptyList(), isPrivate,
            )
            checkpoint = initialCheckpoint
            checkpointStore.save(initialCheckpoint)
        }

        val totalSegments = segmentCount(probe.totalBytes, segmentSizeBytes)
        if (totalSegments > MAX_SEGMENTS) {
            checkpointStore.remove(control.profileId, control.operationId, isPrivate)
            temporary.delete()
            return null
        }
        val activeCheckpoint = checkNotNull(checkpoint)
        val completedIndices = completedSegmentIndices(activeCheckpoint, totalSegments, segmentSizeBytes)
            ?: run {
                checkpointStore.remove(control.profileId, control.operationId, isPrivate)
                temporary.delete()
                return null
            }
        val completedRanges = activeCheckpoint.completedRanges.toMutableList()
        val received = AtomicLong(completedRanges.sumOf { it.endInclusive - it.start + 1L })
        val lastProgressAt = AtomicLong(0L)
        val missingIndices = (0 until totalSegments.toInt()).filterNot(completedIndices::contains)
        val operationIds = missingIndices.associateWith { control.childOperationId("seg-$it") }
        val attemptCancelled = AtomicBoolean(false)

        try {
            RandomAccessFile(temporary, "rw").use { file ->
                check(file.length() == probe.totalBytes) { "Segment staging file length changed" }
                val channel = file.channel
                var first = 0
                while (first < missingIndices.size) {
                    checkActive(control, attemptCancelled)
                    val endExclusive = minOf(first + maxConcurrency, missingIndices.size)
                    val batch = missingIndices.subList(first, endExclusive)
                    val batchIds = batch.map { checkNotNull(operationIds[it]) }
                    val completed = CountDownLatch(batchIds.size)
                    val futures = batchIds.mapIndexed { offset, operationId ->
                        val index = batch[offset]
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
                        if (cause is RangeNotSafeException) throw cause
                        if (cause is InterruptedException) {
                            Thread.currentThread().interrupt()
                            throw CancellationException("Segmented download interrupted")
                        }
                        if (cause is CancellationException) throw cause
                        throw IllegalStateException("Segmented download failed", cause)
                    }

                    // Persist only after every segment in this batch is complete and
                    // the corresponding file bytes have been forced to stable storage.
                    channel.force(false)
                    batch.forEach { index ->
                        val start = index.toLong() * segmentSizeBytes
                        val length = minOf(segmentSizeBytes, probe.totalBytes - start)
                        completedRanges += NativeHttpCompletedRange(start, start + length - 1L)
                    }
                    completedRanges.sortBy(NativeHttpCompletedRange::start)
                    val updatedCheckpoint = createCheckpoint(
                        control, url, temporary, probe, segmentSizeBytes, completedRanges, isPrivate,
                    )
                    checkpointStore.save(updatedCheckpoint)
                    first = endExclusive
                }

                checkActive(control, attemptCancelled)
                val coveredBytes = completedRanges.sumOf { it.endInclusive - it.start + 1L }
                check(coveredBytes == probe.totalBytes) { "Segment checkpoint coverage is incomplete" }
                channel.force(true)
            }

            checkActive(control, attemptCancelled)
            check(!destination.exists()) { "Download staging destination was created concurrently" }
            check(temporary.renameTo(destination)) {
                "Completed segmented download could not be moved into staging"
            }
            checkpointStore.remove(control.profileId, control.operationId, isPrivate)
            runCatching { onProgress(probe.totalBytes, probe.totalBytes) }
            return NativeRangeDownloadResult(
                bytesWritten = probe.totalBytes,
                totalBytes = probe.totalBytes,
                mimeType = probe.mimeType,
                finalUrl = probe.finalUrl
            )
        } catch (_: NativeHttpPauseException) {
            val savedBytes = completedRanges.sumOf { it.endInclusive - it.start + 1L }
            return NativeRangeDownloadResult(
                bytesWritten = savedBytes,
                totalBytes = probe.totalBytes,
                mimeType = probe.mimeType,
                finalUrl = probe.finalUrl,
                isPaused = true,
                checkpointSaved = checkpointStore.load(
                    control.profileId, control.operationId, isPrivate
                ) != null
            )
        } catch (error: RangeNotSafeException) {
            checkpointStore.remove(control.profileId, control.operationId, isPrivate)
            temporary.delete()
            return null
        } catch (error: Throwable) {
            if (control.isCancelled() || error is CancellationException) {
                checkpointStore.remove(control.profileId, control.operationId, isPrivate)
                temporary.delete()
                throw CancellationException("Download cancelled").also { it.initCause(error) }
            }
            val savedCheckpoint = checkpointStore.load(
                control.profileId, control.operationId, isPrivate
            )
            val retainedCheckpoint = temporary.isFile &&
                temporary.length() == probe.totalBytes && savedCheckpoint != null
            if (retainedCheckpoint) {
                val savedBytes = checkNotNull(savedCheckpoint).completedRanges.sumOf {
                    it.endInclusive - it.start + 1L
                }
                runCatching { onProgress(savedBytes, probe.totalBytes) }
            } else {
                checkpointStore.remove(control.profileId, control.operationId, isPrivate)
                temporary.delete()
            }
            throw error
        }
    }

    private fun isValidCheckpoint(
        checkpoint: NativeHttpCheckpoint,
        sourceUrl: String,
        temporary: File,
        segmentSizeBytes: Long
    ): Boolean {
        if (checkpoint.transferMode != MODE_SEGMENTED ||
            checkpoint.sourceUrl != sourceUrl ||
            checkpoint.stagingPath != temporary.absolutePath ||
            checkpoint.segmentSizeBytes != segmentSizeBytes ||
            !temporary.isFile || temporary.length() != checkpoint.totalBytes
        ) return false
        val count = segmentCount(checkpoint.totalBytes, segmentSizeBytes)
        if (count > MAX_SEGMENTS) return false
        return completedSegmentIndices(checkpoint, count, segmentSizeBytes) != null
    }

    private fun completedSegmentIndices(
        checkpoint: NativeHttpCheckpoint,
        totalSegments: Long,
        segmentSizeBytes: Long
    ): Set<Int>? {
        val result = mutableSetOf<Int>()
        checkpoint.completedRanges.forEach { range ->
            if (range.start % segmentSizeBytes != 0L) return null
            val index = range.start / segmentSizeBytes
            if (index < 0L || index >= totalSegments) return null
            val expectedLength = minOf(segmentSizeBytes, checkpoint.totalBytes - range.start)
            if (range.endInclusive != range.start + expectedLength - 1L) return null
            if (!result.add(index.toInt())) return null
        }
        return result
    }

    private fun createCheckpoint(
        control: NativeHttpDownloadControl,
        sourceUrl: String,
        temporary: File,
        probe: Probe,
        segmentSizeBytes: Long,
        completedRanges: List<NativeHttpCompletedRange>,
        isPrivate: Boolean,
    ) = NativeHttpCheckpoint(
        profileId = control.profileId,
        operationId = control.operationId,
        isPrivate = isPrivate,
        sourceUrl = sourceUrl,
        finalUrl = probe.finalUrl,
        stagingPath = temporary.absolutePath,
        totalBytes = probe.totalBytes,
        contentEncoding = "identity",
        validatorHeader = probe.validator.headerName,
        validatorValue = probe.validator.value,
        transferMode = MODE_SEGMENTED,
        segmentSizeBytes = segmentSizeBytes,
        completedRanges = completedRanges.toList(),
        mimeType = probe.mimeType
    )

    private fun fetchProbe(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        expectedMimeType: String?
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

            val etag = response.header("etag")
                ?.takeIf { it.isNotBlank() && !it.trimStart().startsWith("W/", true) }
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
                mimeType = response.header("content-type")?.substringBefore(';')?.trim()
                    ?.takeIf(String::isNotBlank) ?: expectedMimeType,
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

    private fun segmentCount(totalBytes: Long, segmentSizeBytes: Long) =
        (totalBytes - 1L) / segmentSizeBytes + 1L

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
        const val PART_SUFFIX = ".part"
        const val MODE_SEGMENTED = "segmented"
        val CONTENT_RANGE = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$", RegexOption.IGNORE_CASE)
    }
}
