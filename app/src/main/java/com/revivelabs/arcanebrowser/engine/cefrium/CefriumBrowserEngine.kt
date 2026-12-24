package com.revivelabs.arcanebrowser.engine.cefrium

import android.app.Activity
import com.cefrium.CefriumBrowser
import com.cefrium.CefriumProfile
import com.revivelabs.arcanebrowser.engine.api.BrowserEngine
import com.revivelabs.arcanebrowser.engine.api.BrowserSession
import com.revivelabs.arcanebrowser.engine.api.BrowserSessionConfiguration
import com.revivelabs.arcanebrowser.engine.api.BrowserSessionListener

/** Cefrium implementation kept behind the app-owned engine contract. */
class CefriumBrowserEngine : BrowserEngine {
    override fun createSession(
        activity: Activity,
        configuration: BrowserSessionConfiguration,
        listener: BrowserSessionListener
    ): BrowserSession {
        val browser = when {
            configuration.isPrivate -> CefriumBrowser.createWithSurface(activity, true)
            configuration.profileId != null ->
                CefriumBrowser.createWithSurface(
                    activity,
                    CefriumProfile.get(configuration.profileId)
                )
            else -> CefriumBrowser.createWithSurface(activity)
        }
        return CefriumBrowserSession(browser, activity, listener)
    }
}
