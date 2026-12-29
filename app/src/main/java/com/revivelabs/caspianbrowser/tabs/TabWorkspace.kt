package com.revivelabs.caspianbrowser.tabs

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Owns durable tab identity and in-memory private tabs.
 * Engine sessions are deliberately managed separately.
 */
class TabWorkspace(context: Context, private val selectedProfileId: () -> String = { DEFAULT_PROFILE }) {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    private val tabs = mutableListOf<BrowserTab>()
    private var selectedId: String? = null

    init {
        restoreNormalTabs()
        if (tabs.isEmpty()) tabs += newTab(isPrivate = false)
        selectedId = preferences.getString(KEY_SELECTED_ID, null)
            ?.takeIf { id -> tabs.any { it.id == id } }
            ?: tabs.first().id
        persist()
    }

    fun allTabs(): List<BrowserTab> = tabs.toList()

    fun selectedTab(): BrowserTab = tabs.first { it.id == selectedId }

    fun createTab(isPrivate: Boolean, profileId: String = selectedProfileId()): BrowserTab {
        if (isPrivate) clearSplitTabs()
        val tab = newTab(isPrivate, profileId)
        tabs += tab
        selectedId = tab.id
        persist()
        return tab
    }

    fun selectTab(id: String): Boolean {
        if (tabs.none { it.id == id }) return false
        val split = splitTabIds()
        if (split != null && id !in split.toList()) clearSplitTabs()
        selectedId = id
        persist()
        return true
    }

    fun closeTab(id: String): BrowserTab? {
        val index = tabs.indexOfFirst { it.id == id }
        if (index < 0) return null
        val removed = tabs.removeAt(index)
        if (splitTabIds()?.let { removed.id in it.toList() } == true) clearSplitTabs()
        if (tabs.isEmpty()) tabs += newTab(isPrivate = false)
        if (selectedId == id) {
            val previousNormalId = if (removed.isPrivate && tabs.none(BrowserTab::isPrivate)) {
                preferences.getString(KEY_SELECTED_ID, null)
                    ?.takeIf { savedId -> tabs.any { !it.isPrivate && it.id == savedId } }
            } else {
                null
            }
            selectedId = previousNormalId
                ?: tabs[(index - 1).coerceAtLeast(0).coerceAtMost(tabs.lastIndex)].id
        }
        persist()
        return removed
    }

    /** Remove all in-memory private tabs when the browser task is finished. */
    fun clearPrivateTabs() {
        val selectedWasPrivate = selectedTab().isPrivate
        val previousNormalId = preferences.getString(KEY_SELECTED_ID, null)
        tabs.removeAll(BrowserTab::isPrivate)
        if (tabs.isEmpty()) tabs += newTab(isPrivate = false)
        if (selectedWasPrivate || tabs.none { it.id == selectedId }) {
            selectedId = tabs.firstOrNull { it.id == previousNormalId }?.id
                ?: tabs.first().id
        }
        persist()
    }

    fun moveTab(id: String, offset: Int): Boolean {
        val from = tabs.indexOfFirst { it.id == id }
        if (from < 0 || offset == 0) return false
        val to = (from + offset).coerceIn(0, tabs.lastIndex)
        if (from == to) return false
        val tab = tabs.removeAt(from)
        tabs.add(to, tab)
        persist()
        return true
    }

    fun setSplitTabs(firstId: String, secondId: String): Boolean {
        if (firstId == secondId) return false
        val first = tabs.firstOrNull { it.id == firstId } ?: return false
        val second = tabs.firstOrNull { it.id == secondId } ?: return false
        if (first.isPrivate || second.isPrivate || tabs.any(BrowserTab::isPrivate)) return false
        preferences.edit()
            .putString(KEY_SPLIT_FIRST, firstId)
            .putString(KEY_SPLIT_SECOND, secondId)
            .apply()
        return true
    }

    fun splitTabIds(): Pair<String, String>? {
        val first = preferences.getString(KEY_SPLIT_FIRST, null)
        val second = preferences.getString(KEY_SPLIT_SECOND, null)
        if (first == null || second == null) {
            if (first != null || second != null) clearSplitTabs()
            return null
        }
        val valid = first != second &&
            tabs.any { it.id == first && !it.isPrivate } &&
            tabs.any { it.id == second && !it.isPrivate } &&
            tabs.none { it.isPrivate }
        if (!valid) {
            clearSplitTabs()
            return null
        }
        return first to second
    }

    fun clearSplitTabs() {
        preferences.edit()
            .remove(KEY_SPLIT_FIRST)
            .remove(KEY_SPLIT_SECOND)
            .apply()
    }

    fun updateTab(id: String, url: String?, title: String) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index < 0) return
        tabs[index] = tabs[index].copy(url = url, title = title.ifBlank { "New tab" })
        persist()
    }

    fun setNeedsRecovery(id: String, needsRecovery: Boolean) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index < 0) return
        tabs[index] = tabs[index].copy(needsRecovery = needsRecovery)
        persist()
    }

    private fun newTab(isPrivate: Boolean, profileId: String = selectedProfileId()) = BrowserTab(
        id = UUID.randomUUID().toString(),
        profileId = if (isPrivate) null else profileId,
        isPrivate = isPrivate,
        url = null,
        title = "New tab"
    )

    private fun restoreNormalTabs() {
        val saved = preferences.getString(KEY_TABS, null) ?: return
        runCatching {
            val array = JSONArray(saved)
            val restoredIds = mutableSetOf<String>()
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id")
                    .takeIf { it.isNotBlank() && it != "null" && restoredIds.add(it) }
                    ?: continue
                val profileId = item.optString("profileId", DEFAULT_PROFILE)
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?: DEFAULT_PROFILE
                val url = item.optString("url")
                    .takeIf { it.isNotBlank() && it != "null" }
                val title = item.optString("title")
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?: "New tab"
                tabs += BrowserTab(
                    id = id,
                    profileId = profileId,
                    isPrivate = false,
                    url = url,
                    title = title,
                    needsRecovery = item.optBoolean("needsRecovery", false)
                )
            }
        }.onFailure { tabs.clear() }
    }

    private fun persist() {
        val normalTabs = JSONArray()
        tabs.filterNot { it.isPrivate }.forEach { tab ->
            normalTabs.put(JSONObject().apply {
                put("id", tab.id)
                put("profileId", tab.profileId ?: DEFAULT_PROFILE)
                put("url", tab.url)
                put("title", tab.title)
                put("needsRecovery", tab.needsRecovery)
            })
        }
        val selectedNormalId = selectedTabOrNull()?.takeUnless { it.isPrivate }?.id
        preferences.edit().apply {
            putString(KEY_TABS, normalTabs.toString())
            // A private selection must not erase the last restorable normal tab.
            if (selectedNormalId != null) putString(KEY_SELECTED_ID, selectedNormalId)
        }.apply()
    }

    private fun selectedTabOrNull() = tabs.firstOrNull { it.id == selectedId }

    private companion object {
        const val PREFERENCES = "caspian_tab_workspace"
        const val KEY_TABS = "normal_tabs"
        const val KEY_SELECTED_ID = "selected_normal_tab"
        const val KEY_SPLIT_FIRST = "split_first_tab"
        const val KEY_SPLIT_SECOND = "split_second_tab"
        const val DEFAULT_PROFILE = "default"
    }
}
