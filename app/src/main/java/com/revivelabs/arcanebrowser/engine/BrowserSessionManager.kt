package com.revivelabs.arcanebrowser.engine

import android.app.Activity
import com.revivelabs.arcanebrowser.engine.api.BrowserEngine
import com.revivelabs.arcanebrowser.engine.api.BrowserSession
import com.revivelabs.arcanebrowser.engine.api.BrowserSessionConfiguration
import com.revivelabs.arcanebrowser.engine.api.BrowserSessionListener
import com.revivelabs.arcanebrowser.tabs.BrowserTab
import java.util.LinkedHashMap

/**
 * Process-owned live-session cache. It never retains an Activity.
 *
 * All methods must be called on the main thread because engine sessions and
 * their Views are UI-thread confined.
 */
class BrowserSessionManager(
    private val engine: BrowserEngine,
    private val maxLiveSessions: Int = DEFAULT_MAX_LIVE_SESSIONS
) {
    private val sessions = LinkedHashMap<String, BrowserSession>(4, 0.75f, true)
    private var activeTabId: String? = null

    init {
        require(maxLiveSessions >= 1)
    }

    fun activate(
        tab: BrowserTab,
        activity: Activity,
        listener: BrowserSessionListener
    ): BrowserSession {
        if (activeTabId != tab.id) {
            activeTabId?.let(sessions::get)?.detachFromHost()
        }
        val existing = sessions[tab.id]
        if (existing != null) {
            activeTabId = tab.id
            existing.attachToHost(activity)
            return existing
        }

        evictUntilCapacity()
        val session = engine.createSession(
            activity,
            BrowserSessionConfiguration(
                profileId = tab.profileId,
                isPrivate = tab.isPrivate
            ),
            listener
        )
        sessions[tab.id] = session
        activeTabId = tab.id
        return session
    }

    fun closeTab(tabId: String) {
        sessions.remove(tabId)?.close()
        if (activeTabId == tabId) activeTabId = null
    }

    fun onHostPause() {
        sessions.values.forEach(BrowserSession::onHostPause)
    }

    fun onHostResume() {
        sessions.values.forEach(BrowserSession::onHostResume)
    }

    /** Detach surfaces before an Activity is destroyed; sessions remain cached. */
    fun detachFromHost() {
        sessions.values.forEach(BrowserSession::detachFromHost)
    }

    fun closeAll() {
        sessions.values.forEach(BrowserSession::close)
        sessions.clear()
        activeTabId = null
    }

    fun liveSessionCount(): Int = sessions.size

    fun activeTabId(): String? = activeTabId

    private fun evictUntilCapacity() {
        while (sessions.size >= maxLiveSessions) {
            val eldestInactive = sessions.entries.firstOrNull { it.key != activeTabId }
                ?: error("No inactive browser session available for eviction")
            sessions.remove(eldestInactive.key)
            eldestInactive.value.close()
        }
    }

    private companion object {
        const val DEFAULT_MAX_LIVE_SESSIONS = 2
    }
}
