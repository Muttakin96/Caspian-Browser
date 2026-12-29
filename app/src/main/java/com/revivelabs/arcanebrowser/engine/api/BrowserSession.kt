package com.revivelabs.caspianbrowser.engine.api

import android.app.Activity
import android.view.View

interface BrowserSession {
    val view: View

    /** Rebinds the engine surface to the current Activity without changing page state. */
    fun attachToHost(activity: Activity): View

    /** Releases Activity/View references while keeping the browser session alive. */
    fun detachFromHost()

    fun loadUrl(url: String)
    fun goBack()
    fun goForward()
    fun reload()
    fun stopLoading()
    fun setContentProtectionEnabled(enabled: Boolean)
    fun setContentProtectionExceptions(sites: Set<String>)

    fun canGoBack(): Boolean
    fun canGoForward(): Boolean

    fun onHostPause()
    fun onHostResume()
    fun close()
}
