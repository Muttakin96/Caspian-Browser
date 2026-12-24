package com.revivelabs.arcanebrowser.engine.api

interface BrowserSessionListener {\n    fun onPermissionRequest(request: BrowserPermissionRequest)\n    fun onPermissionRequestCanceled(requestId: String)
    fun onNavigationStateChanged(state: BrowserNavigationState)
    fun onPageTitleChanged(title: String?)
    fun onLoadProgressChanged(progress: Int)
    fun onLoadStarted(url: String?)
    fun onLoadFinished(url: String?)
    fun onLoadFailed(url: String?, errorCode: Int, description: String?)
}
