package com.revivelabs.caspianbrowser.engine.api

import android.app.Activity
import com.revivelabs.caspianbrowser.engine.api.BrowserCookieHeaderProvider

/**
 * Application-owned boundary around an embedded browser engine.
 * Engine-specific types must not cross this interface.
 */
interface BrowserEngine {
    fun createSession(
        activity: Activity,
        configuration: BrowserSessionConfiguration,
        listener: BrowserSessionListener
    ): BrowserSession

    fun cookieHeaderProvider(profileId: String?, isPrivate: Boolean): BrowserCookieHeaderProvider

    fun observeDownloads(
        profileId: String?,
        isPrivate: Boolean,
        observer: BrowserDownloadObserver
    ): BrowserDownloadSubscription

    fun getDownloads(
        profileId: String?,
        isPrivate: Boolean,
        callback: (List<BrowserDownloadRecord>) -> Unit
    )

    fun listSiteData(profileId: String, callback: (List<BrowserSiteData>) -> Unit)

    fun clearSiteData(profileId: String, site: String, callback: () -> Unit)

    fun listCookies(profileId: String, siteUrl: String, callback: (List<BrowserCookie>) -> Unit)

    fun deleteCookie(profileId: String, siteUrl: String, cookie: BrowserCookie, callback: (Int) -> Unit)

    /** Deletes persistent engine-owned profile data; false means deletion is deferred by the engine. */
    fun deleteProfile(profileId: String): Boolean

    fun controlDownload(
        profileId: String?,
        isPrivate: Boolean,
        downloadId: String,
        action: BrowserDownloadAction,
        callback: (Boolean) -> Unit
    )
}
