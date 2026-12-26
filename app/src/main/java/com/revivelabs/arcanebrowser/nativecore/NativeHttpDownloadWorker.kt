package com.revivelabs.arcanebrowser.nativecore

import com.revivelabs.arcanebrowser.engine.api.BrowserCookieHeaderProvider
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicReference

/** A transfer can be paused without being canceled or losing a valid checkpoint. */
internal class NativeHttpDownloadControl(
    val profileId: String,
    val operationId: String
) {
    private enum class State { RUNNING, PAUSE_REQUESTED, CANCELLED }

    private val state = AtomicReference(State.RUNNING)
    private val responses = java.util.concurrent.ConcurrentHashMap<String, NativeHttpResponse>()
    private val activeOperations = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    fun isCancelled(): Boolean = state.get() == State.CANCELLED
    fun isPauseRequested(): Boolean = state.get() == State.PAUSE_REQUESTED
    fun isStopped(): Boolean = state.get() != State.RUNNING

    fun requestPause() {
        if (state.compareAndSet(State.RUNNING, State.PAUSE_REQUESTED)) stopActiveOperations()
    }

    fun cancel() {
        state.set(State.CANCELLED)
        stopActiveOperations()
    }

    private fun stopActiveOperations() {
        responses.values.forEach { it.cancel() }
        activeOperations.forEach { id ->
            runCatching { NativeCoreBridge.cancelHttp(profileId, id) }
        }
    }

    internal fun registerOperation(id: String) {
        activeOperations += id
        if (isStopped()) runCatching { NativeCoreBridge.cancelHttp(profileId, id) }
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

    internal fun attach(id: String, value: NativeHttpResponse) {
        responses[id] = value
        if (isStopped()) value.cancel()
    }

    internal fun detach(id: String, value: NativeHttpResponse) {
        responses.remove(id, value)
    }

    private companion object {
        const val MAX_OPERATION_ID_LENGTH = 128
    }
}

internal class NativeHttpPauseException : Exception("Download paused")

internal data class NativeHttpDownloadResult(
    val bytesWritten: Long,
    val totalBytes: Long,
    val mimeType: String?,
    val finalUrl: String,
    val isPaused: Boolean = false,
    val checkpointSaved: Boolean = false
)

/**
 * Safe single-stream downloader with validator-backed pause/resume. The caller
 * owns the executor, destination consent, record lifecycle and publication.
 */
internal class NativeHttpDownloadWorker(
    private val requestExecutor: NativeHttpRequestExecutor = NativeHttpRequestExecutor(),
    private val checkpointStore: NativeHttpCheckpointStore? = null
) {
    fun download(
        control: NativeHttpDownloadControl,
        url: String,
        cookieProvider: BrowserCookieHeaderProvider,
        destination: File,
        expectedMimeType: String? = null,
        isPrivate: Boolean = false,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): NativeHttpDownloadResult {
        require(!destination.exists()) { "Download staging destination already exists" }
        val parent = checkNotNull(destination.parentFile) { "Download staging directory is unavailable" }
        check(parent.isDirectory || parent.mkdirs()) { "Download staging directory could not be created" }

        val temporary = File(destination.absolutePath + PART_SUFFIX)
        var checkpoint = checkpointStore?.load(control.profileId, control.operationId, isPrivate)
        var offset = checkpoint?.completedRanges?.singleOrNull()?.let { it.endInclusive + 1L } ?: 0L
        if (checkpoint == null || checkpoint.sourceUrl != url ||
            checkpoint.stagingPath != temporary.absolutePath || !temporary.isFile ||
            temporary.length() != offset || offset <= 0L || offset >= checkpoint.totalBytes
        ) {
            checkpointStore?.remove(control.profileId, control.operationId, isPrivate)
            checkpoint = null
            offset = 0L
            if (temporary.exists()) temporary.delete()
        }

        var response: NativeHttpResponse? = null
        var receivedBytes = offset
        var totalBytes = checkpoint?.totalBytes ?: UNKNOWN_LENGTH
        var mimeType: String? = checkpoint?.mimeType ?: expectedMimeType
        var finalUrl = checkpoint?.finalUrl ?: url
        var validatorHeader: String? = checkpoint?.validatorHeader
        var validatorValue: String? = checkpoint?.validatorValue
        var rangeSupported = checkpoint != null
        var lastProgressAt = 0L

        control.registerOperation(control.operationId)
        try {
            checkActive(control)
            if (checkpoint != null) {
                response = requestExecutor.open(
                    control.profileId, control.operationId, checkpoint.finalUrl, cookieProvider,
                    rangeHeader = "bytes=$offset-", ifRange = checkpoint.validatorValue,
                    isCancelled = control::isStopped
                )
                control.attach(control.operationId, response)
                if (!validResumeResponse(response, checkpoint, offset)) {
                    closeResponse(control, response)
                    response = null
                    checkpointStore?.remove(control.profileId, control.operationId, isPrivate)
                    temporary.delete()
                    checkpoint = null
                    offset = 0L
                    receivedBytes = 0L
                    totalBytes = UNKNOWN_LENGTH
                    validatorHeader = null
                    validatorValue = null
                    rangeSupported = false
                }
            }

            if (response == null) {
                checkActive(control)
                response = requestExecutor.open(
                    control.profileId, control.operationId, url, cookieProvider,
                    isCancelled = control::isStopped
                )
                control.attach(control.operationId, response)
                check(response.statusCode == HTTP_OK) {
                    "Native download requires HTTP 200; received ${response.statusCode}"
                }
                checkIdentityEncoding(response)
                totalBytes = response.header("content-length")?.toLongOrNull()
                    ?.takeIf { it > 0L } ?: UNKNOWN_LENGTH
                finalUrl = response.finalUrl
                mimeType = response.header("content-type")?.substringBefore(';')?.trim()
                    ?.takeIf(String::isNotBlank) ?: expectedMimeType
                rangeSupported = response.header("accept-ranges").equals("bytes", true)
                val etag = response.header("etag")
                    ?.takeIf { it.isNotBlank() && !it.trimStart().startsWith("W/", true) }
                val modified = response.header("last-modified")?.takeIf(String::isNotBlank)
                validatorHeader = if (etag != null) "etag" else if (modified != null) "last-modified" else null
                validatorValue = etag ?: modified
            } else {
                totalBytes = checkpoint!!.totalBytes
                finalUrl = response.finalUrl
                mimeType = response.header("content-type")?.substringBefore(';')?.trim()
                    ?.takeIf(String::isNotBlank) ?: checkpoint.mimeType ?: expectedMimeType
            }

            val activeResponse = checkNotNull(response)
            val output = FileOutputStream(temporary, offset > 0L)
            output.use {
                try {
                    while (true) {
                        checkActive(control)
                        val chunk = activeResponse.readNextChunk() ?: break
                        if (chunk.isEmpty()) continue
                        it.write(chunk)
                        receivedBytes += chunk.size
                        val now = System.nanoTime()
                        if (now - lastProgressAt >= PROGRESS_INTERVAL_NANOS) {
                            runCatching { onProgress(receivedBytes, totalBytes) }
                            lastProgressAt = now
                        }
                    }
                } catch (error: Throwable) {
                    it.fd.sync()
                    if (control.isPauseRequested()) throw NativeHttpPauseException()
                    throw error
                }
                it.fd.sync()
            }

            if (control.isCancelled()) throw CancellationException("Download cancelled")
            check(totalBytes == UNKNOWN_LENGTH || receivedBytes == totalBytes) {
                "Downloaded byte count does not match the verified resource length"
            }
            check(!destination.exists()) { "Download staging destination was created concurrently" }
            check(temporary.renameTo(destination)) { "Completed download could not be moved into staging" }
            checkpointStore?.remove(control.profileId, control.operationId, isPrivate)
            runCatching { onProgress(receivedBytes, totalBytes) }
            return NativeHttpDownloadResult(receivedBytes, totalBytes, mimeType, finalUrl)
        } catch (error: Throwable) {
            if (control.isCancelled()) {
                checkpointStore?.remove(control.profileId, control.operationId, isPrivate)
                temporary.delete()
                throw CancellationException("Download cancelled").also { it.initCause(error) }
            }
            if (control.isPauseRequested() || error is NativeHttpPauseException) {
                val canCheckpoint = receivedBytes > 0L && totalBytes > 0L &&
                    rangeSupported && !validatorHeader.isNullOrBlank() &&
                    !validatorValue.isNullOrBlank() && temporary.isFile &&
                    temporary.length() == receivedBytes
                val saved = if (canCheckpoint && checkpointStore != null) {
                    runCatching {
                        checkpointStore.save(
                            NativeHttpCheckpoint(
                                profileId = control.profileId,
                                operationId = control.operationId,
                                isPrivate = isPrivate,
                                sourceUrl = url,
                                finalUrl = finalUrl,
                                stagingPath = temporary.absolutePath,
                                totalBytes = totalBytes,
                                contentEncoding = "identity",
                                validatorHeader = validatorHeader!!,
                                validatorValue = validatorValue!!,
                                transferMode = "single",
                                segmentSizeBytes = 0L,
                                completedRanges = listOf(NativeHttpCompletedRange(0L, receivedBytes - 1L)),
                                mimeType = mimeType
                            )
                        )
                    }.isSuccess
                } else false
                if (!saved) {
                    temporary.delete()
                    checkpointStore?.remove(control.profileId, control.operationId, isPrivate)
                }
                return NativeHttpDownloadResult(
                    receivedBytes = if (saved) receivedBytes else 0L,
                    totalBytes = if (saved) totalBytes else UNKNOWN_LENGTH,
                    mimeType = mimeType,
                    finalUrl = finalUrl,
                    isPaused = true,
                    checkpointSaved = saved
                )
            }
            val retainedCheckpoint = checkpoint != null && checkpointStore != null &&
                temporary.isFile && temporary.length() >= offset &&
                runCatching {
                    RandomAccessFile(temporary, "rw").use { file ->
                        file.setLength(offset)
                        file.fd.sync()
                    }
                    checkpointStore.load(control.profileId, control.operationId, isPrivate) != null
                }.getOrDefault(false)
            if (retainedCheckpoint) {
                runCatching { onProgress(offset, checkNotNull(checkpoint).totalBytes) }
            } else {
                checkpointStore?.remove(control.profileId, control.operationId, isPrivate)
                temporary.delete()
            }
            throw error
        } finally {
            response?.let { closeResponse(control, it) }
            control.finishOperation(control.operationId)
        }
    }

    private fun validResumeResponse(
        response: NativeHttpResponse,
        checkpoint: NativeHttpCheckpoint,
        offset: Long
    ): Boolean {
        if (response.statusCode != HTTP_PARTIAL_CONTENT || response.finalUrl != checkpoint.finalUrl) return false
        if (!isIdentityEncoding(response)) return false
        val range = CONTENT_RANGE.matchEntire(response.header("content-range")?.trim().orEmpty()) ?: return false
        if (range.groupValues[1].toLongOrNull() != offset ||
            range.groupValues[2].toLongOrNull() != checkpoint.totalBytes - 1L ||
            range.groupValues[3].toLongOrNull() != checkpoint.totalBytes
        ) return false
        if (response.header(checkpoint.validatorHeader) != checkpoint.validatorValue) return false
        val expectedLength = checkpoint.totalBytes - offset
        return response.header("content-length")?.toLongOrNull()?.let { it == expectedLength } != false
    }

    private fun closeResponse(control: NativeHttpDownloadControl, response: NativeHttpResponse) {
        control.detach(control.operationId, response)
        response.close()
    }

    private fun checkIdentityEncoding(response: NativeHttpResponse) {
        check(isIdentityEncoding(response)) {
            "Encoded HTTP responses are not supported by the native download path"
        }
    }

    private fun isIdentityEncoding(response: NativeHttpResponse): Boolean {
        val encoding = response.header("content-encoding")
        return encoding.isNullOrBlank() || encoding.equals("identity", true)
    }

    private fun checkActive(control: NativeHttpDownloadControl) {
        if (control.isCancelled() || Thread.currentThread().isInterrupted) {
            throw CancellationException("Download cancelled")
        }
        if (control.isPauseRequested()) throw NativeHttpPauseException()
    }

    private companion object {
        const val HTTP_OK = 200
        const val HTTP_PARTIAL_CONTENT = 206
        const val UNKNOWN_LENGTH = -1L
        const val PART_SUFFIX = ".part"
        const val PROGRESS_INTERVAL_NANOS = 250_000_000L
        val CONTENT_RANGE = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$", RegexOption.IGNORE_CASE)
    }
}
