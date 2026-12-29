package com.revivelabs.caspianbrowser.settings

/** In-memory exceptions shared only by the current incognito session. */
class PrivateContentProtectionState {
    private val allowedSites = linkedSetOf<String>()

    fun sites(): Set<String> = allowedSites.toSet()

    fun toggle(site: String): Set<String> {
        if (!allowedSites.add(site)) allowedSites.remove(site)
        return sites()
    }

    fun clear() {
        allowedSites.clear()
    }
}
