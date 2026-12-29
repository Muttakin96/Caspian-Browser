package com.revivelabs.caspianbrowser.storage

import android.content.Context
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionDecision
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionType

/**
 * Stores normal-profile decisions persistently and private decisions only in memory.
 * Decisions are scoped to exact web origins and individual permission types.
 */
data class StoredBrowserPermission(
    val origin: String,
    val permission: BrowserPermissionType,
    val decision: BrowserPermissionDecision
)

class BrowserPermissionStore(context: Context) {
    private val preferences = context.getSharedPreferences(
        "caspian_site_permissions",
        Context.MODE_PRIVATE
    )
    private val privateDecisions = mutableMapOf<String, BrowserPermissionDecision>()

    fun decision(
        profileId: String?,
        isPrivate: Boolean,
        origin: String,
        permission: BrowserPermissionType
    ): BrowserPermissionDecision? {
        val key = key(profileId, origin, permission)
        return if (isPrivate) {
            privateDecisions[key]
        } else {
            preferences.getString(key, null)?.let {
                runCatching { BrowserPermissionDecision.valueOf(it) }.getOrNull()
            }
        }
    }

    fun save(
        profileId: String?,
        isPrivate: Boolean,
        origin: String,
        permissions: Set<BrowserPermissionType>,
        decision: BrowserPermissionDecision
    ) {
        val keys = permissions.map { key(profileId, origin, it) }
        if (isPrivate) {
            keys.forEach { privateDecisions[it] = decision }
        } else {
            preferences.edit().apply {
                keys.forEach { putString(it, decision.name) }
            }.apply()
        }
    }


    fun entries(profileId: String?, isPrivate: Boolean = false): List<StoredBrowserPermission> {
        val selectedProfile = profileId ?: "default"
        val source = if (isPrivate) privateDecisions.mapValues { it.value.name } else preferences.all
        return source.mapNotNull { (key, value) ->
            val parts = key.split('|', limit = 3)
            if (parts.size != 3 || parts[0] != selectedProfile || value !is String) {
                return@mapNotNull null
            }
            val permission = runCatching {
                BrowserPermissionType.valueOf(parts[2])
            }.getOrNull() ?: return@mapNotNull null
            val decision = runCatching {
                BrowserPermissionDecision.valueOf(value)
            }.getOrNull() ?: return@mapNotNull null
            StoredBrowserPermission(parts[1], permission, decision)
        }.sortedWith(compareBy({ it.origin }, { it.permission.name }))
    }

    fun remove(
        profileId: String?,
        origin: String,
        permission: BrowserPermissionType,
        isPrivate: Boolean = false
    ) {
        val key = key(profileId, origin, permission)
        if (isPrivate) privateDecisions.remove(key)
        else preferences.edit().remove(key).apply()
    }

    fun clearPrivateDecisions() {
        privateDecisions.clear()
    }

    fun deleteProfile(profileId: String) {
        val prefix = "$profileId|"
        preferences.edit().apply {
            preferences.all.keys.filter { it.startsWith(prefix) }.forEach { remove(it) }
        }.apply()
    }

    private fun key(
        profileId: String?,
        origin: String,
        permission: BrowserPermissionType
    ): String = "${profileId ?: "default"}|${origin.trimEnd('/')}|${permission.name}"
}
