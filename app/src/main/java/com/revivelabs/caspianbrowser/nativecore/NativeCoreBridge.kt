package com.revivelabs.caspianbrowser.nativecore

internal class NativeCoreBridge private constructor() {
    companion object {
        private const val EXPECTED_API_VERSION = 2
        private const val EXPECTED_CORE_NAME = "caspian-core"
        private const val HTTP_GET = 0
        private const val HTTP_HEAD = 1
        private const val MAX_PROFILE_ID_LENGTH = 64
        private const val MAX_OPERATION_ID_LENGTH = 128
        private const val MAX_URL_LENGTH = 8 * 1024
        private const val MAX_COOKIE_HEADER_LENGTH = 8 * 1024
        private const val MAX_RANGE_HEADER_LENGTH = 256
        private const val MAX_IF_RANGE_LENGTH = 1024

        @Volatile
        private var initialized = false

        init {
            System.loadLibrary("caspian_jni")
        }

        @JvmStatic
        private external fun nativeApiVersion(): Int

        @JvmStatic
        private external fun nativeCoreName(): String

        @JvmStatic
        private external fun nativeHttpOpen(
            profileId: String,
            operationId: String,
            url: String,
            cookieHeader: String?,
            rangeHeader: String?,
            ifRange: String?,
            method: Int
        ): Long

        @JvmStatic
        private external fun nativeHttpStatus(handle: Long): Int

        @JvmStatic
        private external fun nativeHttpHeader(handle: Long, name: String): String?

        @JvmStatic
        private external fun nativeHttpFinalUrl(handle: Long): String?

        @JvmStatic
        private external fun nativeHttpRead(handle: Long): ByteArray?

        @JvmStatic
        private external fun nativeHttpCancel(handle: Long): Boolean

        @JvmStatic
        private external fun nativeHttpCancelById(profileId: String, operationId: String): Boolean

        @JvmStatic
        private external fun nativeHttpClose(handle: Long)

        @Synchronized
        fun initialize() {
            if (initialized) return
            check(nativeApiVersion() == EXPECTED_API_VERSION) {
                "Incompatible Caspian native API version"
            }
            check(nativeCoreName() == EXPECTED_CORE_NAME) {
                "Unexpected Caspian native core"
            }
            initialized = true
        }

        fun openHttp(
            profileId: String,
            operationId: String,
            url: String,
            headOnly: Boolean = false,
            cookieHeader: String? = null,
            rangeHeader: String? = null,
            ifRange: String? = null
        ): NativeHttpResponse {
            require(profileId.isNotBlank() && profileId.length <= MAX_PROFILE_ID_LENGTH) {
                "Invalid profile ID length"
            }
            require(operationId.isNotBlank() && operationId.length <= MAX_OPERATION_ID_LENGTH) {
                "Invalid operation ID length"
            }
            require(url.isNotBlank() && url.length <= MAX_URL_LENGTH) {
                "Invalid URL length"
            }
            require(cookieHeader == null || cookieHeader.length <= MAX_COOKIE_HEADER_LENGTH) {
                "Cookie header exceeds the maximum length"
            }
            require(rangeHeader == null || rangeHeader.length <= MAX_RANGE_HEADER_LENGTH) {
                "Range header exceeds the maximum length"
            }
            require(ifRange == null || ifRange.length <= MAX_IF_RANGE_LENGTH) {
                "If-Range header exceeds the maximum length"
            }
            require(ifRange == null || rangeHeader != null) {
                "If-Range requires a Range request"
            }
            initialize()
            val handle = nativeHttpOpen(
                profileId,
                operationId,
                url,
                cookieHeader,
                rangeHeader,
                ifRange,
                if (headOnly) HTTP_HEAD else HTTP_GET
            )
            check(handle > 0L) { "Native HTTP operation could not be opened" }

            try {
                val statusCode = nativeHttpStatus(handle)
                val finalUrl = checkNotNull(nativeHttpFinalUrl(handle)) {
                    "Native HTTP response URL is unavailable"
                }
                return NativeHttpResponse(handle, statusCode, finalUrl)
            } catch (error: Throwable) {
                nativeHttpClose(handle)
                throw error
            }
        }

        internal fun responseHeader(handle: Long, name: String): String? = nativeHttpHeader(handle, name)

        internal fun readHttp(handle: Long): ByteArray? = nativeHttpRead(handle)

        internal fun cancelHttp(handle: Long): Boolean = nativeHttpCancel(handle)

        fun cancelHttp(profileId: String, operationId: String): Boolean {
            initialize()
            return nativeHttpCancelById(profileId, operationId)
        }

        internal fun closeHttp(handle: Long) = nativeHttpClose(handle)
    }
}
