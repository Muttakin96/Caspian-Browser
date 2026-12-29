package com.revivelabs.caspianbrowser.engine.cefrium

import android.app.Activity
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.cefrium.CefriumBrowser
import com.cefrium.CefriumProfile
import com.revivelabs.caspianbrowser.settings.BrowserPreferences
import com.revivelabs.caspianbrowser.settings.PrivateContentProtectionState
import com.cefrium.CefriumCookie
import com.revivelabs.caspianbrowser.engine.api.BrowserCookie
import com.revivelabs.caspianbrowser.engine.api.BrowserCookieHeaderProvider
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadAction
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.caspianbrowser.engine.api.BrowserEngine
import com.revivelabs.caspianbrowser.engine.api.BrowserSession
import com.revivelabs.caspianbrowser.engine.api.BrowserSessionConfiguration
import com.revivelabs.caspianbrowser.engine.api.BrowserSessionListener
import com.revivelabs.caspianbrowser.engine.api.BrowserSiteData

/** Cefrium implementation kept behind the app-owned engine contract. */
class CefriumBrowserEngine(
    private val preferences: BrowserPreferences,
    private val privateProtection: PrivateContentProtectionState
) : BrowserEngine {
    private val mainHandler = Handler(Looper.getMainLooper())
    override fun createSession(
        activity: Activity,
        configuration: BrowserSessionConfiguration,
        listener: BrowserSessionListener
    ): BrowserSession {
        val profileId = configuration.profileId ?: "default"
        val profile = if (configuration.isPrivate) CefriumProfile.incognito() else CefriumProfile.get(profileId)
        if (configuration.isPrivate) profile.setAdBlockExceptions(privateProtection.sites())
        else profile.setAdBlockExceptions(preferences.adBlockExceptions(profileId))
        val browser = when {
            configuration.isPrivate -> CefriumBrowser.createWithSurface(activity, true)
            configuration.profileId != null -> CefriumBrowser.createWithSurface(activity, profile)
            else -> CefriumBrowser.createWithSurface(activity)
        }
        browser.setAdBlockEnabled(if (configuration.isPrivate) true else preferences.adBlockingEnabled(profileId))
        browser.setMediaSessionEnabled(true)
        return CefriumBrowserSession(
            browser,
            activity,
            listener,
            configuration.isPrivate,
            profile,
            if (configuration.isPrivate) null else profileId
        )
    }
    override fun cookieHeaderProvider(
        profileId: String?,
        isPrivate: Boolean
    ): BrowserCookieHeaderProvider {
        val profile = resolveProfile(profileId, isPrivate)
        return BrowserCookieHeaderProvider { url, callback ->
            val uri = Uri.parse(url)
            if (uri.host.isNullOrBlank() ||
                !(uri.scheme.equals("http", true) || uri.scheme.equals("https", true))
            ) {
                callback(null)
            } else {
                mainHandler.post {
                    profile.cookieManager.getCookie(url) { value ->
                        callback(value?.takeIf(String::isNotBlank))
                    }
                }
            }
        }
    }

    override fun observeDownloads(
        profileId: String?,
        isPrivate: Boolean,
        observer: BrowserDownloadObserver
    ): BrowserDownloadSubscription {
        val profile = resolveProfile(profileId, isPrivate)
        val cefriumObserver = com.cefrium.CefriumProfile.DownloadObserver { download ->
            observer.onDownloadChanged(download.toRecord(profileId, isPrivate))
        }
        profile.setDownloadObserver(cefriumObserver)
        return BrowserDownloadSubscription {
            profile.setDownloadObserver(null)
        }
    }

    override fun getDownloads(
        profileId: String?,
        isPrivate: Boolean,
        callback: (List<BrowserDownloadRecord>) -> Unit
    ) {
        resolveProfile(profileId, isPrivate).getDownloads { downloads ->
            callback(downloads.map { it.toRecord(profileId, isPrivate) })
        }
    }


    override fun controlDownload(
        profileId: String?,
        isPrivate: Boolean,
        downloadId: String,
        action: BrowserDownloadAction,
        callback: (Boolean) -> Unit
    ) {
        resolveProfile(profileId, isPrivate).getDownloads { downloads ->
            val download = downloads.firstOrNull { it.getGuid() == downloadId }
            val changed = when {
                download == null -> false
                action == BrowserDownloadAction.PAUSE -> download.pause()
                action == BrowserDownloadAction.RESUME -> download.resume()
                action == BrowserDownloadAction.CANCEL -> download.cancel()
                action == BrowserDownloadAction.REMOVE -> download.remove()
                else -> false
            }
            callback(changed)
        }
    }

    override fun listSiteData(profileId: String, callback: (List<BrowserSiteData>) -> Unit) {
        resolveProfile(profileId, false).listSiteData { sites ->
            callback(sites.map { BrowserSiteData(it.site, it.storageBytes, it.cookieCount) })
        }
    }

    override fun clearSiteData(profileId: String, site: String, callback: () -> Unit) {
        resolveProfile(profileId, false).clearSiteData(site, callback)
    }

    override fun listCookies(profileId: String, siteUrl: String, callback: (List<BrowserCookie>) -> Unit) {
        val host = siteUrl.toCookieUri().host.orEmpty().lowercase()
        resolveProfile(profileId, false).cookieManager.getCookies(null) { cookies ->
            callback(cookies.filter { cookie ->
                val domain = cookie.getDomain().removePrefix(".").lowercase()
                host == domain || host.endsWith(".$domain")
            }.map { it.toBrowserCookie() })
        }
    }

    override fun deleteCookie(
        profileId: String,
        siteUrl: String,
        cookie: BrowserCookie,
        callback: (Int) -> Unit
    ) {
        val base = siteUrl.toCookieUri()
        val scheme = if (cookie.isSecure) "https" else base.scheme ?: "https"
        val cookieUrl = base.buildUpon()
            .scheme(scheme)
            .path(cookie.path.ifBlank { "/" })
            .build()
            .toString()
        resolveProfile(profileId, false).cookieManager.removeCookies(cookieUrl, cookie.name, callback)
    }

    private fun String.toCookieUri(): Uri =
        Uri.parse(if (contains("://")) this else "https://$this")

    private fun CefriumCookie.toBrowserCookie() = BrowserCookie(
        name = getName(),
        domain = getDomain(),
        path = getPath(),
        expiresAtMillis = getExpiresAtMillis(),
        isSecure = isSecure(),
        isHttpOnly = isHttpOnly(),
        sameSite = getSameSite().name
    )

    override fun deleteProfile(profileId: String): Boolean =
        CefriumProfile.delete(profileId)

    private fun resolveProfile(profileId: String?, isPrivate: Boolean): CefriumProfile =
        when {
            isPrivate -> CefriumProfile.incognito()
            profileId != null -> CefriumProfile.get(profileId)
            else -> CefriumProfile.getDefault()
        }

    private fun CefriumProfile.Download.toRecord(
        profileId: String?,
        isPrivate: Boolean
    ) = BrowserDownloadRecord(
        id = getGuid(),
        profileId = profileId,
        isPrivate = isPrivate,
        url = getUrl(),
        filePath = getPath(),
        mimeType = getMimeType(),
        receivedBytes = getReceivedBytes(),
        totalBytes = getTotalBytes(),
        state = when (getState()) {
            CefriumProfile.DOWNLOAD_IN_PROGRESS -> "IN_PROGRESS"
            CefriumProfile.DOWNLOAD_COMPLETE -> "COMPLETE"
            CefriumProfile.DOWNLOAD_CANCELED -> "CANCELED"
            CefriumProfile.DOWNLOAD_INTERRUPTED -> "INTERRUPTED"
            else -> "UNKNOWN"
        },
        interruptionReason = getInterruptReason(),
        canResume = canResume(),
        isPaused = isPaused(),
        startTimeMillis = getStartTime(),
        endTimeMillis = getEndTime()
    )

}
