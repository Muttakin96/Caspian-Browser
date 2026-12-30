package com.revivelabs.caspianbrowser.engine

import android.app.Activity
import com.revivelabs.caspianbrowser.engine.api.BrowserCookie
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadAction
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.caspianbrowser.engine.api.BrowserEngine
import com.revivelabs.caspianbrowser.engine.api.BrowserNavigationState
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionRequest
import com.revivelabs.caspianbrowser.engine.api.BrowserSession
import com.revivelabs.caspianbrowser.engine.api.BrowserSessionConfiguration
import com.revivelabs.caspianbrowser.engine.api.BrowserSessionListener
import com.revivelabs.caspianbrowser.engine.api.BrowserSiteData
import com.revivelabs.caspianbrowser.tabs.BrowserTab
import java.util.LinkedHashMap

/**
 * Process-owned live-session cache. It never retains an Activity or a destroyed
 * Activity's listener.
 *
 * All methods must be called on the main thread because engine sessions and
 * their Views are UI-thread confined.
 */
class BrowserSessionManager(
    private val engine: BrowserEngine,
    private val maxLiveSessions: Int = DEFAULT_MAX_LIVE_SESSIONS,
    private val onRendererTerminated: (String) -> Unit = {}
) {
    private val sessions = LinkedHashMap<String, BrowserSession>(4, 0.75f, true)
    private val listeners = mutableMapOf<String, SessionListenerProxy>()
    private var activeTabId: String? = null
    private var splitTabIds: Set<String> = emptySet()
    private var privateContextKeeper: BrowserSession? = null

    init {
        require(maxLiveSessions >= 2) {
            "At least two browser instances are required to preserve private context"
        }
    }

    fun activate(
        tab: BrowserTab,
        activity: Activity,
        listener: BrowserSessionListener
    ): BrowserSession {
        splitTabIds = emptySet()
        if (activeTabId != tab.id) {
            activeTabId?.let(sessions::get)?.detachFromHost()
        }

        if (tab.isPrivate) ensurePrivateContextKeeper(activity)

        val pageCapacity = pageSessionCapacity()
        val existing = sessions[tab.id]
        if (existing != null) {
            listeners.getValue(tab.id).delegate = listener
            activeTabId = tab.id
            existing.attachToHost(activity)
            return existing
        }

        evictToCapacity(pageCapacity - 1, protectedTabId = tab.id)
        val listenerProxy = SessionListenerProxy(tab.id, listener, onRendererTerminated)
        val session = engine.createSession(
            activity,
            BrowserSessionConfiguration(
                profileId = tab.profileId,
                isPrivate = tab.isPrivate
            ),
            listenerProxy
        )
        session.attachToHost(activity)
        sessions[tab.id] = session
        listeners[tab.id] = listenerProxy
        activeTabId = tab.id
        tab.url?.takeUnless { tab.needsRecovery }?.let(session::loadUrl)
        return session
    }

    /**
     * Keep exactly two normal page sessions live for split-window browsing.
     * Private tabs and the private-context keeper are incompatible with split mode.
     */
    fun activateSplit(
        first: BrowserTab,
        second: BrowserTab,
        activity: Activity,
        firstListener: BrowserSessionListener,
        secondListener: BrowserSessionListener
    ): Map<String, BrowserSession> {
        require(first.id != second.id && !first.isPrivate && !second.isPrivate) {
            "Split view requires two distinct normal tabs"
        }
        require(privateContextKeeper == null) {
            "Split view is unavailable while the private context is active"
        }
        require(maxLiveSessions >= 2) { "The browser session budget cannot support split view" }

        val requestedIds = setOf(first.id, second.id)
        splitTabIds = requestedIds
        activeTabId?.takeIf { it !in requestedIds }?.let { sessions[it]?.detachFromHost() }
        sessions.keys.filter { it !in requestedIds }.toList().forEach(::closeTab)

        fun obtain(tab: BrowserTab, listener: BrowserSessionListener): BrowserSession {
            val existing = sessions[tab.id]
            if (existing != null) {
                listeners.getValue(tab.id).delegate = listener
                existing.attachToHost(activity)
                return existing
            }
            check(sessions.size < maxLiveSessions) { "Browser session budget exceeded" }
            val proxy = SessionListenerProxy(tab.id, listener, onRendererTerminated)
            val session = engine.createSession(
                activity,
                BrowserSessionConfiguration(profileId = tab.profileId, isPrivate = false),
                proxy
            )
            session.attachToHost(activity)
            sessions[tab.id] = session
            listeners[tab.id] = proxy
            tab.url?.takeUnless { tab.needsRecovery }?.let(session::loadUrl)
            return session
        }

        val firstSession = obtain(first, firstListener)
        val secondSession = obtain(second, secondListener)
        activeTabId = first.id
        return mapOf(first.id to firstSession, second.id to secondSession)
    }

    /**
     * Synchronize the keeper with TabWorkspace after tab creation or closure.
     * Pass true while any private tab exists. The Activity is used to create
     * or rebind the keeper; the session adapter must not retain it strongly.
     *
     * When the final private tab is closed, close its page session first, then
     * call this with false so the keeper is the final incognito browser closed.
     */
    fun synchronizePrivateContext(hasPrivateTabs: Boolean, activity: Activity) {
        if (hasPrivateTabs) {
            ensurePrivateContextKeeper(activity, rebindExisting = true)
        } else {
            privateContextKeeper?.close()
            privateContextKeeper = null
        }
    }


    /**
     * Release inactive page renderers when Android reports memory pressure.
     * The active tab and the private-context keeper are always preserved.
     * A closed inactive tab is recreated from its saved tab URL when selected.
     */
    fun trimInactiveSessionsForMemoryPressure() {
        val protectedIds = splitTabIds.ifEmpty {
            setOfNotNull(activeTabId ?: sessions.keys.lastOrNull())
        }
        while (sessions.size > protectedIds.size) {
            val eldest = sessions.entries.firstOrNull { it.key !in protectedIds } ?: break
            sessions.remove(eldest.key)
            listeners.remove(eldest.key)?.delegate = NO_OP_LISTENER
            eldest.value.close()
        }
    }

    fun listSiteData(profileId: String, callback: (List<BrowserSiteData>) -> Unit) =
        engine.listSiteData(profileId, callback)

    fun clearSiteData(profileId: String, site: String, callback: () -> Unit) =
        engine.clearSiteData(profileId, site, callback)

    fun listCookies(profileId: String, siteUrl: String, callback: (List<BrowserCookie>) -> Unit) =
        engine.listCookies(profileId, siteUrl, callback)

    fun deleteCookie(profileId: String, siteUrl: String, cookie: BrowserCookie, callback: (Int) -> Unit) =
        engine.deleteCookie(profileId, siteUrl, cookie, callback)

    fun deleteProfile(profileId: String): Boolean = engine.deleteProfile(profileId)

    fun cookieHeaderProvider(profileId: String?, isPrivate: Boolean) =
        engine.cookieHeaderProvider(profileId, isPrivate)

    fun observeDownloads(
        profileId: String?,
        isPrivate: Boolean,
        observer: BrowserDownloadObserver
    ): BrowserDownloadSubscription =
        engine.observeDownloads(profileId, isPrivate, observer)

    fun getDownloads(
        profileId: String?,
        isPrivate: Boolean,
        callback: (List<BrowserDownloadRecord>) -> Unit
    ) = engine.getDownloads(profileId, isPrivate, callback)


    fun controlDownload(
        profileId: String?,
        isPrivate: Boolean,
        downloadId: String,
        action: BrowserDownloadAction,
        callback: (Boolean) -> Unit
    ) = engine.controlDownload(profileId, isPrivate, downloadId, action, callback)

    /** Collapse a two-pane session set before returning to single-tab mode. */
    fun retainOnly(tabId: String) {
        splitTabIds = emptySet()
        if (tabId !in sessions) {
            sessions.keys.toList().forEach(::closeTab)
            activeTabId = null
            return
        }
        evictToCapacity(1, protectedTabId = tabId)
        activeTabId = tabId
    }

    fun closeTab(tabId: String) {
        splitTabIds = splitTabIds - tabId
        listeners.remove(tabId)?.delegate = NO_OP_LISTENER
        sessions.remove(tabId)?.close()
        if (activeTabId == tabId) activeTabId = null
    }

    fun onHostPause() {
        sessions.values.forEach(BrowserSession::onHostPause)
        privateContextKeeper?.onHostPause()
    }

    fun onHostResume() {
        sessions.values.forEach(BrowserSession::onHostResume)
        privateContextKeeper?.onHostResume()
    }

    /** Detach surfaces and release Activity-owned listeners before recreation. */
    fun detachFromHost() {
        sessions.values.forEach(BrowserSession::detachFromHost)
        listeners.values.forEach { it.delegate = NO_OP_LISTENER }
        privateContextKeeper?.detachFromHost()
    }

    fun closeAll() {
        sessions.values.forEach(BrowserSession::close)
        sessions.clear()
        listeners.values.forEach { it.delegate = NO_OP_LISTENER }
        listeners.clear()
        splitTabIds = emptySet()
        privateContextKeeper?.close()
        privateContextKeeper = null
        activeTabId = null
    }

    /** Includes the hidden keeper because it consumes a browser-instance slot. */
    fun liveSessionCount(): Int =
        sessions.size + if (privateContextKeeper != null) 1 else 0

    fun activeTabId(): String? = activeTabId

    private fun ensurePrivateContextKeeper(
        activity: Activity,
        rebindExisting: Boolean = false
    ) {
        privateContextKeeper?.let { keeper ->
            if (rebindExisting) {
                keeper.attachToHost(activity)
                keeper.detachFromHost()
            }
            return
        }

        evictToCapacity(capacity = 1, protectedTabId = activeTabId)
        privateContextKeeper = engine.createSession(
            activity,
            BrowserSessionConfiguration(profileId = null, isPrivate = true),
            NO_OP_LISTENER
        ).also { it.detachFromHost() }
    }

    private fun pageSessionCapacity(): Int =
        if (privateContextKeeper != null) 1 else maxLiveSessions

    private fun evictToCapacity(capacity: Int, protectedTabId: String?) {
        while (sessions.size > capacity) {
            val eldest = sessions.entries.firstOrNull { it.key != protectedTabId }
                ?: error("No inactive browser session available for eviction")
            sessions.remove(eldest.key)
            listeners.remove(eldest.key)?.delegate = NO_OP_LISTENER
            if (activeTabId == eldest.key) activeTabId = null
            eldest.value.close()
        }
    }

    private class SessionListenerProxy(
        private val tabId: String,
        var delegate: BrowserSessionListener,
        private val onRendererTerminated: (String) -> Unit
    ) : BrowserSessionListener {
        override fun onRendererTerminated(status: String, errorCode: Int) {
            onRendererTerminated(tabId)
            delegate.onRendererTerminated(status, errorCode)
        }
        override fun onDownloadRequested(request: BrowserDownloadRequest) =
            delegate.onDownloadRequested(request.copy(tabId = tabId))
        override fun onPermissionRequest(request: BrowserPermissionRequest) =
            delegate.onPermissionRequest(request)
        override fun onPermissionRequestCanceled(requestId: String) =
            delegate.onPermissionRequestCanceled(requestId)
        override fun onNavigationStateChanged(state: BrowserNavigationState) =
            delegate.onNavigationStateChanged(state)
        override fun onPageTitleChanged(title: String?) =
            delegate.onPageTitleChanged(title)
        override fun onLoadProgressChanged(progress: Int) =
            delegate.onLoadProgressChanged(progress)
        override fun onLoadStarted(url: String?) =
            delegate.onLoadStarted(url)
        override fun onLoadFinished(url: String?) =
            delegate.onLoadFinished(url)
        override fun onLoadFailed(url: String?, errorCode: Int, description: String?) =
            delegate.onLoadFailed(url, errorCode, description)
    }

    private companion object {
        const val DEFAULT_MAX_LIVE_SESSIONS = 2

        val NO_OP_LISTENER = object : BrowserSessionListener {
            override fun onDownloadRequested(request: BrowserDownloadRequest) = request.cancel()
            override fun onPermissionRequest(request: BrowserPermissionRequest) = request.deny()
            override fun onPermissionRequestCanceled(requestId: String) = Unit
            override fun onNavigationStateChanged(state: BrowserNavigationState) = Unit
            override fun onPageTitleChanged(title: String?) = Unit
            override fun onLoadProgressChanged(progress: Int) = Unit
            override fun onLoadStarted(url: String?) = Unit
            override fun onLoadFinished(url: String?) = Unit
            override fun onLoadFailed(url: String?, errorCode: Int, description: String?) = Unit
        }
    }
}
