package com.revivelabs.arcanebrowser.settings

import android.content.Context

class BrowserPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(
        PREFERENCES_FILE,
        Context.MODE_PRIVATE
    )

    fun searchEngine(profileId: String = DEFAULT_PROFILE): SearchEngine {
        val storedName = preferences.getString(searchKey(profileId), null)
            ?: if (profileId == DEFAULT_PROFILE) preferences.getString(KEY_SEARCH_ENGINE, null) else null
        return SearchEngine.values().firstOrNull { it.name == storedName }
            ?: SearchEngine.GOOGLE
    }

    fun setSearchEngine(engine: SearchEngine, profileId: String = DEFAULT_PROFILE) {
        preferences.edit().putString(searchKey(profileId), engine.name).apply()
    }

    fun removeProfile(profileId: String) {
        preferences.edit().remove(searchKey(profileId)).apply()
    }

    private fun searchKey(profileId: String) = "search_engine_$profileId"

    private companion object {
        const val PREFERENCES_FILE = "arcane_preferences"
        const val KEY_SEARCH_ENGINE = "search_engine"
        const val DEFAULT_PROFILE = "default"
    }
}
