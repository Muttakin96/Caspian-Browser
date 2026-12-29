package com.revivelabs.caspianbrowser.nativecore

import android.os.Looper
import com.revivelabs.caspianbrowser.engine.api.BrowserCookieHeaderProvider
import java.net.URI
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Opens one HTTP request while resolving redirects explicitly.
 *
 * Must run on a worker thread: Cefrium delivers cookie callbacks on the UI thread,
 * while native HTTP open/read operations are synchronous to their caller.
 */
internal class NativeHttpRequestExecutor {
    fun open(
        profileId: String,
        operationId: String,
        initialUrl: String,
        cookieProvider: BrowserCookieHeaderProvider,
        headOnly: Boolean = false,
        rangeHeader: String? = null,
        ifRange: String? = null,
        isCancelled: () -> Boolean = { false }
    ): NativeHttpResponse {
        check(Looper.myLooper() != Looper.getMainLooper()) {
            "Native HTTP requests must run off the main thread"
        }

        var targetUrl = validateUrl(initialUrl)
        var currentIfRange = ifRange
        repeat(MAX_REDIRECTS + 1) { redirectCount ->
            checkActive(isCancelled)
            var cookieHeader = readCookieHeader(cookieProvider, targetUrl, isCancelled)
            val response = try {
                NativeCoreBridge.openHttp(
                    profileId = profileId,
                    operationId = operationId,
                    url = targetUrl,
                    headOnly = headOnly,
                    cookieHeader = cookieHeader,
                    rangeHeader = rangeHeader,
                    ifRange = currentIfRange
                )
            } finally {
                cookieHeader = null
            }

            if (isCancelled()) {
                response.close()
                throw java.util.concurrent.CancellationException("Download cancelled")
            }
            if (response.statusCode !in REDIRECT_STATUSES) return response
            val location = try {
                response.header("location")
            } catch (error: Throwable) {
                response.close()
                throw error
            }
            if (location.isNullOrBlank()) return response
            if (redirectCount == MAX_REDIRECTS) {
                response.close()
                throw IllegalStateException("HTTP redirect limit exceeded")
            }

            val nextUrl = try {
                URI(targetUrl).resolve(location).toString()
            } catch (error: Exception) {
                response.close()
                throw IllegalStateException("Invalid HTTP redirect target", error)
            }
            val validatedNextUrl = try {
                validateUrl(nextUrl)
            } catch (error: Throwable) {
                response.close()
                throw error
            }
            val previousScheme = URI(targetUrl).scheme
            val nextScheme = URI(validatedNextUrl).scheme
            response.close()
            check(!(previousScheme.equals("https", true) && nextScheme.equals("http", true))) {
                "HTTPS-to-HTTP redirect downgrade is not supported by the native path"
            }
            targetUrl = validatedNextUrl
            currentIfRange = null
        }
        throw IllegalStateException("HTTP redirect resolution failed")
    }

    private fun readCookieHeader(
        provider: BrowserCookieHeaderProvider,
        url: String,
        isCancelled: () -> Boolean
    ): String? {
        val result = AtomicReference<String?>()
        val completed = AtomicBoolean(false)
        val latch = CountDownLatch(1)
        provider.getCookieHeader(url) { value ->
            if (completed.compareAndSet(false, true)) {
                result.set(value?.takeIf(String::isNotBlank))
                latch.countDown()
            }
        }
        try {
            var waitedMs = 0L
            while (!latch.await(COOKIE_CALLBACK_POLL_MS, TimeUnit.MILLISECONDS)) {
                checkActive(isCancelled)
                waitedMs += COOKIE_CALLBACK_POLL_MS
                if (waitedMs >= COOKIE_CALLBACK_TIMEOUT_MS) {
                    completed.set(true)
                    result.set(null)
                    throw IllegalStateException("Profile cookie lookup timed out")
                }
            }
            checkActive(isCancelled)
        } catch (error: InterruptedException) {
            completed.set(true)
            result.set(null)
            Thread.currentThread().interrupt()
            throw IllegalStateException("Profile cookie lookup interrupted", error)
        } catch (error: Throwable) {
            completed.set(true)
            result.set(null)
            throw error
        }
        return result.getAndSet(null)
    }

    private fun checkActive(isCancelled: () -> Boolean) {
        if (isCancelled() || Thread.currentThread().isInterrupted) {
            throw java.util.concurrent.CancellationException("Download cancelled")
        }
    }

    private fun validateUrl(value: String): String {
        val uri = try {
            URI(value)
        } catch (error: Exception) {
            throw IllegalArgumentException("Invalid download URL", error)
        }
        require(
            uri.scheme?.lowercase()?.let(HTTP_SCHEMES::contains) == true &&
                !uri.host.isNullOrBlank() &&
                uri.rawUserInfo == null
        ) { "Only credential-free HTTP and HTTPS URLs are supported" }
        return uri.toASCIIString()
    }

    private companion object {
        const val MAX_REDIRECTS = 10
        const val COOKIE_CALLBACK_TIMEOUT_MS = 5_000L
        const val COOKIE_CALLBACK_POLL_MS = 100L
        val HTTP_SCHEMES = setOf("http", "https")
        val REDIRECT_STATUSES = setOf(301, 302, 303, 307, 308)
    }
}
