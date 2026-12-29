package com.revivelabs.caspianbrowser.nativecore

/**
 * Owns one native HTTP response stream. Read on a background thread and always close it.
 * A null chunk means end-of-stream; cancellation and transport failures throw.
 */
internal class NativeHttpResponse internal constructor(
    private val handle: Long,
    val statusCode: Int,
    val finalUrl: String
) : AutoCloseable {
    @Volatile
    private var closed = false

    fun header(name: String): String? {
        check(!closed) { "HTTP response is closed" }
        return NativeCoreBridge.responseHeader(handle, name)
    }

    fun readNextChunk(): ByteArray? {
        check(!closed) { "HTTP response is closed" }
        return NativeCoreBridge.readHttp(handle)
    }

    fun cancel(): Boolean {
        if (closed) return false
        return NativeCoreBridge.cancelHttp(handle)
    }

    override fun close() {
        if (closed) return
        closed = true
        NativeCoreBridge.closeHttp(handle)
    }
}
