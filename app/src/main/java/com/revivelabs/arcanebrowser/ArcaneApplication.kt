package com.revivelabs.arcanebrowser

import android.app.Application
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.arcanebrowser.engine.cefrium.CefriumBrowserEngine
import com.revivelabs.arcanebrowser.downloads.BrowserDownloadCoordinator
import com.revivelabs.arcanebrowser.tabs.TabWorkspace
import com.revivelabs.arcanebrowser.profiles.BrowserProfileStore
import com.revivelabs.arcanebrowser.storage.BrowserPermissionStore
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ArcaneApplication : Application() {
    var pendingDownloadRequest: BrowserDownloadRequest? = null
    var isPickingDownloadDestination: Boolean = false

    val downloadExecutor: ExecutorService by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "ArcaneDownloadPublisher").apply { isDaemon = true }
        }
    }

    val profileStore: BrowserProfileStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserProfileStore(this)
    }

    val tabWorkspace: TabWorkspace by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TabWorkspace(this, profileStore::selectedProfileId)
    }

    val browserSessions: BrowserSessionManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserSessionManager(CefriumBrowserEngine()) { tabId ->
            tabWorkspace.setNeedsRecovery(tabId, true)
        }
    }

    val browserPermissionStore: BrowserPermissionStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserPermissionStore(this)
    }

    val downloadCoordinator: BrowserDownloadCoordinator by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserDownloadCoordinator(this, browserSessions, profileStore, downloadExecutor)
    }
}
