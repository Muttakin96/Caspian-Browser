package com.revivelabs.arcanebrowser.engine.api

interface BrowserSessionListener {
    fun onRendererTerminated(status: String, errorCode: Int) {}
    fun onDownloadRequested(request: BrowserDownloadRequest) { request.cancel() }
    fun onDownloadUpdated(update: BrowserDownloadUpdate) {}
    fun onPermissionRequest(request: BrowserPermissionRequest)
    fun onPermissionRequestCanceled(requestId: String)
    fun onNavigationStateChanged(state: BrowserNavigationState)
    fun onPageTitleChanged(title: String?)
    fun onLoadProgressChanged(progress: Int)
    fun onLoadStarted(url: String?)
    fun onLoadFinished(url: String?)
    fun onLoadFailed(url: String?, errorCode: Int, description: String?)
}
