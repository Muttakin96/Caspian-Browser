package com.revivelabs.arcanebrowser.engine.api

interface BrowserSessionListener {
    fun onNavigationStateChanged(state: BrowserNavigationState)
    fun onPageTitleChanged(title: String?)
    fun onLoadProgressChanged(progress: Int)
    fun onLoadStarted(url: String?)
    fun onLoadFinished(url: String?)
    fun onLoadFailed(url: String?, errorCode: Int, description: String?)
}
