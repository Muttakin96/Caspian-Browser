package com.revivelabs.arcanebrowser.engine.api

import android.app.Activity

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
}
