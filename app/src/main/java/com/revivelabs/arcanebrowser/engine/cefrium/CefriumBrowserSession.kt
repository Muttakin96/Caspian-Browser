package com.revivelabs.arcanebrowser.engine.cefrium

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import com.cefrium.CefriumBrowser
import com.cefrium.CefriumChromeClient
import com.cefrium.CefriumDownloadClient
import com.cefrium.CefriumLoadError
import com.cefrium.CefriumNavigationClient
import com.cefrium.CefriumPermission
import com.cefrium.CefriumPermissionRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadUpdate
import com.revivelabs.arcanebrowser.engine.api.BrowserNavigationState
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionType
import com.revivelabs.arcanebrowser.engine.api.BrowserSession
import com.revivelabs.arcanebrowser.engine.api.BrowserSessionListener
import java.lang.ref.WeakReference
import java.util.IdentityHashMap

/** Surface-mode Cefrium session. All calls and callbacks are UI-thread confined. */
internal class CefriumBrowserSession(
    private val browser: CefriumBrowser,
    activity: Activity,
    private val listener: BrowserSessionListener
) : BrowserSession {
    private var hostActivity = WeakReference(activity)
    private var surface = browser.surfaceContainer
    private var closed = false
    private var nextPermissionRequestId = 0L
    private val pendingPermissionRequests = IdentityHashMap<CefriumPermissionRequest, String>()

    override val view: View
        get() = surface

    init {
        browser.setNavigationClient(object : CefriumNavigationClient {
            override fun onUrlChanged(browser: CefriumBrowser, url: String) {
                publishNavigationState()
            }

            override fun onLoadStart(browser: CefriumBrowser, url: String) {
                listener.onLoadStarted(url)
                publishNavigationState(isLoading = true)
            }

            override fun onLoadingStateChanged(
                browser: CefriumBrowser,
                loading: Boolean,
                canGoBack: Boolean,
                canGoForward: Boolean
            ) {
                val url = browser.url.orEmpty()
                publishNavigationState(loading, canGoBack, canGoForward)
                if (!loading && url.isNotEmpty()) listener.onLoadFinished(url)
            }

            override fun onProgressChanged(browser: CefriumBrowser, percent: Int) {
                listener.onLoadProgressChanged(percent)
            }

            override fun onLoadError(browser: CefriumBrowser, error: CefriumLoadError) {
                listener.onLoadFailed(
                    error.failedUrl.orEmpty(),
                    error.errorCode,
                    error.description.orEmpty()
                )
            }

            override fun onRenderProcessTerminated(
                browser: CefriumBrowser,
                status: com.cefrium.CefriumRendererTerminationStatus,
                errorCode: Int
            ) {
                denyPendingPermissionRequests()
                listener.onRendererTerminated(status.name, errorCode)
            }
        })
        browser.setChromeClient(object : CefriumChromeClient {
            override fun onTitleChanged(browser: CefriumBrowser, title: String) {
                listener.onPageTitleChanged(title)
            }

            override fun onPermissionRequest(
                browser: CefriumBrowser,
                request: CefriumPermissionRequest
            ) {
                val requestId = (++nextPermissionRequestId).toString()
                pendingPermissionRequests[request] = requestId
                val permissions = request.getPermissions().mapNotNull { permission ->
                    when (permission) {
                        CefriumPermission.CAMERA -> BrowserPermissionType.CAMERA
                        CefriumPermission.CLIPBOARD_READ -> BrowserPermissionType.CLIPBOARD_READ
                        CefriumPermission.GEOLOCATION -> BrowserPermissionType.GEOLOCATION
                        CefriumPermission.MICROPHONE -> BrowserPermissionType.MICROPHONE
                        CefriumPermission.NFC -> BrowserPermissionType.NFC
                        CefriumPermission.NOTIFICATIONS -> BrowserPermissionType.NOTIFICATIONS
                        CefriumPermission.OTHER -> BrowserPermissionType.OTHER
                        else -> null
                    }
                }.toSet()
                listener.onPermissionRequest(
                    BrowserPermissionRequest(
                        id = requestId,
                        origin = request.getOrigin(),
                        permissions = permissions,
                        grantAction = {
                            pendingPermissionRequests.remove(request)
                            request.grant()
                        },
                        denyAction = {
                            pendingPermissionRequests.remove(request)
                            request.deny()
                        }
                    )
                )
            }

            override fun onPermissionRequestCanceled(
                browser: CefriumBrowser,
                request: CefriumPermissionRequest
            ) {
                pendingPermissionRequests.remove(request)?.let(
                    listener::onPermissionRequestCanceled
                )
            }
        })
        browser.setDownloadClient(object : CefriumDownloadClient {
            override fun onBeforeDownload(
                browser: CefriumBrowser,
                item: CefriumBrowser.DownloadItem,
                callback: CefriumBrowser.BeforeDownloadCallback
            ) {
                listener.onDownloadRequested(
                    BrowserDownloadRequest(
                        id = item.getId(),
                        url = item.getUrl(),
                        suggestedName = item.getSuggestedName(),
                        mimeType = item.getMimeType(),
                        allowAction = { path -> callback.allow(path) },
                        cancelAction = callback::cancel
                    )
                )
            }

            override fun onDownloadUpdated(
                browser: CefriumBrowser,
                item: CefriumBrowser.DownloadItem
            ) {
                listener.onDownloadUpdated(
                    BrowserDownloadUpdate(
                        id = item.getId(),
                        url = item.getUrl(),
                        fileName = item.getSuggestedName(),
                        mimeType = item.getMimeType(),
                        destinationPath = item.getFullPath(),
                        receivedBytes = item.getReceivedBytes(),
                        totalBytes = item.getTotalBytes(),
                        percentComplete = item.getPercentComplete(),
                        isComplete = item.isComplete(),
                        isCanceled = item.isCanceled(),
                        isPaused = item.isPaused(),
                        isInterrupted = item.isInterrupted(),
                        currentSpeedBytesPerSecond = item.getCurrentSpeed(),
                        interruptionReason = item.getInterruption().name
                    )
                )
            }
        })
    }

    override fun attachToHost(activity: Activity): View {
        check(!closed) { "Browser session is closed" }
        val previousActivity = hostActivity.get()
        if (previousActivity !== activity) {
            browser.moveToActivity(activity)
            surface = browser.surfaceContainer
        }
        (surface.parent as? ViewGroup)?.removeView(surface)
        hostActivity = WeakReference(activity)
        return surface
    }

    override fun detachFromHost() {
        if (closed) return
        denyPendingPermissionRequests()
        (surface.parent as? ViewGroup)?.removeView(surface)
        // Keep only a weak reference so a later Activity can be distinguished
        // without extending the old Activity's lifetime.
    }

    override fun loadUrl(url: String) = browser.loadUrl(url)
    override fun goBack() = browser.goBack()
    override fun goForward() = browser.goForward()
    override fun reload() = browser.reload()
    override fun stopLoading() = browser.stopLoading()
    override fun canGoBack(): Boolean = browser.canGoBack()
    override fun canGoForward(): Boolean = browser.canGoForward()
    override fun onHostPause() = browser.onPause()
    override fun onHostResume() = browser.onResume()

    override fun close() {
        if (closed) return
        detachFromHost()
        denyPendingPermissionRequests()
        browser.close()
        hostActivity.clear()
        closed = true
    }

    private fun denyPendingPermissionRequests() {
        pendingPermissionRequests.keys.toList().forEach { it.deny() }
        pendingPermissionRequests.clear()
    }

    private fun publishNavigationState(
        loading: Boolean = browser.progress < 100,
        canGoBack: Boolean = browser.canGoBack(),
        canGoForward: Boolean = browser.canGoForward()
    ) {
        listener.onNavigationStateChanged(
            BrowserNavigationState(
                url = browser.url.orEmpty(),
                canGoBack = canGoBack,
                canGoForward = canGoForward,
                isLoading = loading
            )
        )
    }
}
