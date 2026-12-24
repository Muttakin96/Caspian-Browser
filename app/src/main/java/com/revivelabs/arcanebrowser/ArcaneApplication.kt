package com.revivelabs.arcanebrowser

import android.app.Application
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.cefrium.CefriumBrowserEngine
import com.revivelabs.arcanebrowser.tabs.TabWorkspace
import com.revivelabs.arcanebrowser.storage.BrowserPermissionStore

class ArcaneApplication : Application() {
    val tabWorkspace: TabWorkspace by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TabWorkspace(this)
    }

    val browserSessions: BrowserSessionManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserSessionManager(CefriumBrowserEngine()) { tabId ->
            tabWorkspace.setNeedsRecovery(tabId, true)
        }
    }

    val browserPermissionStore: BrowserPermissionStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserPermissionStore(this)
    }
}
