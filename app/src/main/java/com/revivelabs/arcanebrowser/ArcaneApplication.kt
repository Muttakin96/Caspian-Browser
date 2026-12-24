package com.revivelabs.arcanebrowser

import android.app.Application
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.cefrium.CefriumBrowserEngine
import com.revivelabs.arcanebrowser.tabs.TabWorkspace

class ArcaneApplication : Application() {
    val tabWorkspace: TabWorkspace by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TabWorkspace(this)
    }

    val browserSessions: BrowserSessionManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserSessionManager(CefriumBrowserEngine())
    }
}
