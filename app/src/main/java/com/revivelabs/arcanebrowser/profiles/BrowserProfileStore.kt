package com.revivelabs.caspianbrowser.profiles

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class BrowserProfile(
    val id: String,
    val name: String,
    val isDefault: Boolean = false
)

/** Owns Caspian profile labels and the profile inherited by newly created normal tabs. */
class BrowserProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun profiles(): List<BrowserProfile> {
        val result = mutableListOf(defaultProfile())
        val saved = preferences.getString(KEY_PROFILES, null) ?: return result
        runCatching {
            val array = JSONArray(saved)
            val ids = mutableSetOf(DEFAULT_ID)
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id")
                val name = item.optString("name").trim()
                if (!isValidId(id) || !ids.add(id) || name.isBlank()) continue
                result += BrowserProfile(id, name)
            }
        }
        return result
    }

    fun selectedProfileId(): String {
        val selected = preferences.getString(KEY_SELECTED, DEFAULT_ID)
        return profiles().firstOrNull { it.id == selected }?.id ?: DEFAULT_ID
    }

    fun select(profileId: String): Boolean {
        if (profiles().none { it.id == profileId }) return false
        preferences.edit().putString(KEY_SELECTED, profileId).apply()
        return true
    }

    fun create(name: String): BrowserProfile? {
        val normalized = name.trim()
        if (normalized.isBlank() || profiles().any { it.name.equals(normalized, true) }) return null
        val profile = BrowserProfile("profile_" + UUID.randomUUID().toString().replace("-", ""), normalized)
        saveProfiles(profiles().drop(1) + profile)
        return profile
    }

    fun rename(profileId: String, name: String): Boolean {
        val normalized = name.trim()
        if (normalized.isBlank()) return false
        val current = profiles()
        if (current.none { it.id == profileId } ||
            current.any { it.id != profileId && it.name.equals(normalized, true) }
        ) return false
        if (profileId == DEFAULT_ID) return false
        saveProfiles(current.drop(1).map {
            if (it.id == profileId) it.copy(name = normalized) else it
        })
        return true
    }

    fun remove(profileId: String): Boolean {
        if (profileId == DEFAULT_ID || profiles().none { it.id == profileId }) return false
        val wasSelected = selectedProfileId() == profileId
        saveProfiles(profiles().drop(1).filterNot { it.id == profileId })
        if (wasSelected) select(DEFAULT_ID)
        return true
    }

    private fun saveProfiles(items: List<BrowserProfile>) {
        val array = JSONArray()
        items.forEach { profile ->
            array.put(JSONObject().put("id", profile.id).put("name", profile.name))
        }
        preferences.edit().putString(KEY_PROFILES, array.toString()).apply()
    }

    private fun defaultProfile() = BrowserProfile(DEFAULT_ID, "Default", true)

    private fun isValidId(id: String): Boolean =
        id.matches(Regex("[A-Za-z0-9_-]{1,64}")) && id != "null"

    private companion object {
        const val FILE_NAME = "caspian_profiles"
        const val KEY_PROFILES = "profiles"
        const val KEY_SELECTED = "selected_profile"
        const val DEFAULT_ID = "default"
    }
}
