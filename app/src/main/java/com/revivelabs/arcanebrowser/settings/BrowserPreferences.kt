package com.revivelabs.arcanebrowser.settings

import android.content.Context

class BrowserPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(
        PREFERENCES_FILE,
        Context.MODE_PRIVATE
    )

    fun searchEngine(): SearchEngine {
        val storedName = preferences.getString(KEY_SEARCH_ENGINE, null)
        return SearchEngine.values().firstOrNull { it.name == storedName }
            ?: SearchEngine.GOOGLE
    }

    fun setSearchEngine(engine: SearchEngine) {
        preferences.edit()
            .putString(KEY_SEARCH_ENGINE, engine.name)
            .apply()
    }

    private companion object {
        const val PREFERENCES_FILE = "arcane_preferences"
        const val KEY_SEARCH_ENGINE = "search_engine"
    }
}
