package com.revivelabs.caspianbrowser

import android.app.Application
import android.content.ComponentCallbacks2
import com.cefrium.Cefrium
import com.revivelabs.caspianbrowser.engine.BrowserSessionManager
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.caspianbrowser.engine.cefrium.CefriumBrowserEngine
import com.revivelabs.caspianbrowser.downloads.BrowserDownloadCoordinator
import com.revivelabs.caspianbrowser.downloads.TorrentEngine
import com.revivelabs.caspianbrowser.downloads.TorrentStore
import com.revivelabs.caspianbrowser.downloads.TorrentFilePublisher
import com.revivelabs.caspianbrowser.nativecore.NativeHttpDownloadManager
import com.revivelabs.caspianbrowser.tabs.TabWorkspace
import com.revivelabs.caspianbrowser.profiles.BrowserProfileStore
import com.revivelabs.caspianbrowser.storage.BrowserPermissionStore
import com.revivelabs.caspianbrowser.settings.BrowserPreferences
import com.revivelabs.caspianbrowser.settings.PrivateContentProtectionState
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CaspianApplication : Application() {
    private val torrentEngineDelegate = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TorrentEngine(torrentStore, browserPreferences, torrentFilePublisher)
    }
    private val browserPreferences by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { BrowserPreferences(this) }

    override fun onCreate() {
        super.onCreate()
        Cefrium.downloadAndLoadEasyList(this) { _, _ ->
            Cefrium.downloadAndLoadAdBlockList(
                this,
                "https://easylist.to/easylist/easyprivacy.txt",
                null
            )
        }
    }

    var pendingDownloadRequest: BrowserDownloadRequest? = null
    var isPickingDownloadDestination: Boolean = false
    var pendingTorrentDestinationId: String? = null

    val downloadExecutor: ExecutorService by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "CaspianDownloadPublisher").apply { isDaemon = true }
        }
    }

    val profileStore: BrowserProfileStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserProfileStore(this)
    }

    val tabWorkspace: TabWorkspace by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TabWorkspace(this, profileStore::selectedProfileId)
    }

    val privateContentProtection = PrivateContentProtectionState()

    private val browserSessionsDelegate = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserSessionManager(CefriumBrowserEngine(browserPreferences, privateContentProtection)) { tabId ->
            tabWorkspace.setNeedsRecovery(tabId, true)
        }
    }
    val browserSessions: BrowserSessionManager by browserSessionsDelegate

    val browserPermissionStore: BrowserPermissionStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserPermissionStore(this)
    }

    private val downloadCoordinatorDelegate = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BrowserDownloadCoordinator(this, browserSessions, profileStore, downloadExecutor, nativeHttpDownloads)
    }
    val downloadCoordinator: BrowserDownloadCoordinator by downloadCoordinatorDelegate

    fun isDownloadCoordinatorInitialized(): Boolean = downloadCoordinatorDelegate.isInitialized()

    internal val nativeHttpDownloads: NativeHttpDownloadManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        NativeHttpDownloadManager(this, browserPreferences)
    }

    val torrentStore: TorrentStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TorrentStore(this)
    }

    val torrentFilePublisher: TorrentFilePublisher by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TorrentFilePublisher(this)
    }

    val torrentEngine: TorrentEngine by torrentEngineDelegate

    fun torrentSnapshot(id: String) =
        if (torrentEngineDelegate.isInitialized()) torrentEngineDelegate.value.snapshot(id) else null

    fun saveTorrentResumeDataIfStarted() {
        if (torrentEngineDelegate.isInitialized()) torrentEngineDelegate.value.saveAllResumeData()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW && browserSessionsDelegate.isInitialized()) {
            browserSessionsDelegate.value.trimInactiveSessionsForMemoryPressure()
        }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) saveTorrentResumeDataIfStarted()
    }

}
