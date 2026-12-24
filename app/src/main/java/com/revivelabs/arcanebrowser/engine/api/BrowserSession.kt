package com.revivelabs.arcanebrowser.engine.api

import android.view.View

interface BrowserSession {
    val view: View

    fun loadUrl(url: String)
    fun goBack()
    fun goForward()
    fun reload()
    fun stopLoading()

    fun canGoBack(): Boolean
    fun canGoForward(): Boolean

    fun onHostPause()
    fun onHostResume()
    fun close()
}
