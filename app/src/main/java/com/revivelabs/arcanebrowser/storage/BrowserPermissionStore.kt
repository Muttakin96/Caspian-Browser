package com.revivelabs.arcanebrowser.storage

import android.content.Context
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionDecision
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionType

/**
 * Stores normal-profile decisions persistently and private decisions only in memory.
 * Decisions are scoped to exact web origins and individual permission types.
 */
class BrowserPermissionStore(context: Context) {
    private val preferences = context.getSharedPreferences(
        "arcane_site_permissions",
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

    fun clearPrivateDecisions() {
        privateDecisions.clear()
    }

    private fun key(
        profileId: String?,
        origin: String,
        permission: BrowserPermissionType
    ): String = "${profileId ?: "default"}|${origin.trimEnd('/')}|${permission.name}"
}
