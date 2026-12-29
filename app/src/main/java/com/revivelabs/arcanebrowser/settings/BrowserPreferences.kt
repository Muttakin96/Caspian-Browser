package com.revivelabs.caspianbrowser.settings

import android.content.Context
import android.graphics.Color

enum class DownloadAcceleration {
    OFF, BALANCED, FAST
}

enum class AppearancePalette(
    val displayName: String,
    val backgroundColor: Int,
    val surfaceColor: Int,
    val accentColor: Int
) {
    ARCANE_VIOLET("Caspian Violet", Color.rgb(8, 9, 14), Color.rgb(18, 19, 27), Color.rgb(149, 98, 216)),
    MIDNIGHT_BLUE("Midnight Blue", Color.rgb(7, 11, 19), Color.rgb(16, 23, 35), Color.rgb(91, 145, 218)),
    OBSIDIAN("Obsidian", Color.rgb(8, 8, 9), Color.rgb(20, 20, 22), Color.rgb(170, 170, 180));

    companion object {
        fun fromName(value: String?): AppearancePalette =
            values().firstOrNull { it.name == value } ?: ARCANE_VIOLET
    }
}

class BrowserPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    fun searchEngine(profileId: String = DEFAULT_PROFILE): SearchEngine {
        val storedName = preferences.getString(searchKey(profileId), null)
            ?: if (profileId == DEFAULT_PROFILE) preferences.getString(KEY_SEARCH_ENGINE, null) else null
        return SearchEngine.values().firstOrNull { it.name == storedName } ?: SearchEngine.GOOGLE
    }

    fun setSearchEngine(engine: SearchEngine, profileId: String = DEFAULT_PROFILE) {
        preferences.edit().putString(searchKey(profileId), engine.name).apply()
    }

    fun appearancePalette(profileId: String): AppearancePalette =
        AppearancePalette.fromName(preferences.getString(paletteKey(profileId), null))

    fun setAppearancePalette(palette: AppearancePalette, profileId: String) {
        preferences.edit().putString(paletteKey(profileId), palette.name).apply()
    }

    fun customAccentColor(profileId: String): Int? =
        if (preferences.contains(accentKey(profileId))) preferences.getInt(accentKey(profileId), 0) else null

    fun setCustomAccentColor(color: Int?, profileId: String) {
        preferences.edit().apply {
            if (color == null) remove(accentKey(profileId)) else putInt(accentKey(profileId), color)
        }.apply()
    }

    fun adBlockingEnabled(profileId: String): Boolean = preferences.getBoolean(adBlockingKey(profileId), true)

    fun setAdBlockingEnabled(enabled: Boolean, profileId: String) {
        preferences.edit().putBoolean(adBlockingKey(profileId), enabled).apply()
    }

    fun adBlockExceptions(profileId: String): Set<String> =
        preferences.getStringSet(adBlockExceptionsKey(profileId), emptySet())?.toSet() ?: emptySet()

    fun setAdBlockExceptions(sites: Set<String>, profileId: String) {
        preferences.edit().putStringSet(adBlockExceptionsKey(profileId), sites.toSet()).apply()
    }

    fun showHomeButton(profileId: String): Boolean = preferences.getBoolean(homeButtonKey(profileId), true)
    fun setShowHomeButton(show: Boolean, profileId: String) {
        preferences.edit().putBoolean(homeButtonKey(profileId), show).apply()
    }

    fun compactToolbar(profileId: String): Boolean = preferences.getBoolean(compactToolbarKey(profileId), false)
    fun setCompactToolbar(compact: Boolean, profileId: String) {
        preferences.edit().putBoolean(compactToolbarKey(profileId), compact).apply()
    }

    fun downloadAcceleration(): DownloadAcceleration =
        DownloadAcceleration.values().firstOrNull {
            it.name == preferences.getString(KEY_DOWNLOAD_ACCELERATION, DownloadAcceleration.BALANCED.name)
        } ?: DownloadAcceleration.BALANCED

    fun setDownloadAcceleration(value: DownloadAcceleration) {
        preferences.edit().putString(KEY_DOWNLOAD_ACCELERATION, value.name).apply()
    }

    fun httpSegmentConcurrency(): Int = when (downloadAcceleration()) {
        DownloadAcceleration.OFF -> 1
        DownloadAcceleration.BALANCED -> 3
        DownloadAcceleration.FAST -> 6
    }

    fun httpSegmentSizeBytes(): Long = when (downloadAcceleration()) {
        DownloadAcceleration.OFF -> 4L * 1024L * 1024L
        DownloadAcceleration.BALANCED -> 4L * 1024L * 1024L
        DownloadAcceleration.FAST -> 8L * 1024L * 1024L
    }

    fun torrentConnectionLimit(): Int = when (downloadAcceleration()) {
        DownloadAcceleration.OFF -> DEFAULT_TORRENT_CONNECTIONS
        DownloadAcceleration.BALANCED -> BALANCED_TORRENT_CONNECTIONS
        DownloadAcceleration.FAST -> FAST_TORRENT_CONNECTIONS
    }

    fun torrentSeedingEnabled(): Boolean = preferences.getBoolean(KEY_TORRENT_SEEDING, false)
    fun setTorrentSeedingEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_TORRENT_SEEDING, enabled).apply()
    }

    fun torrentSeedRatioEnabled(): Boolean = preferences.getBoolean(KEY_TORRENT_RATIO_ENABLED, true)
    fun setTorrentSeedRatioEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_TORRENT_RATIO_ENABLED, enabled).apply()
    }

    fun torrentSeedRatioLimit(): Float = preferences.getFloat(KEY_TORRENT_RATIO, 1.0f)
    fun setTorrentSeedRatioLimit(value: Float) {
        preferences.edit().putFloat(KEY_TORRENT_RATIO, value.coerceIn(0.1f, 10.0f)).apply()
    }

    fun torrentSeedTimeEnabled(): Boolean = preferences.getBoolean(KEY_TORRENT_TIME_ENABLED, true)
    fun setTorrentSeedTimeEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_TORRENT_TIME_ENABLED, enabled).apply()
    }

    fun torrentSeedTimeLimitMinutes(): Int = preferences.getInt(KEY_TORRENT_TIME_MINUTES, 60)
    fun setTorrentSeedTimeLimitMinutes(value: Int) {
        preferences.edit().putInt(KEY_TORRENT_TIME_MINUTES, value.coerceIn(1, 1440)).apply()
    }

    fun removeProfile(profileId: String) {
        preferences.edit()
            .remove(searchKey(profileId)).remove(paletteKey(profileId)).remove(accentKey(profileId))
            .remove(homeButtonKey(profileId)).remove(compactToolbarKey(profileId))
            .remove(adBlockingKey(profileId)).remove(adBlockExceptionsKey(profileId)).apply()
    }

    private fun searchKey(profileId: String) = "search_engine_$profileId"
    private fun paletteKey(profileId: String) = "appearance_palette_$profileId"
    private fun accentKey(profileId: String) = "appearance_accent_$profileId"
    private fun adBlockingKey(profileId: String) = "ad_blocking_$profileId"
    private fun adBlockExceptionsKey(profileId: String) = "ad_block_exceptions_$profileId"
    private fun homeButtonKey(profileId: String) = "toolbar_home_$profileId"
    private fun compactToolbarKey(profileId: String) = "toolbar_compact_$profileId"

    private companion object {
        const val PREFERENCES_FILE = "caspian_preferences"
        const val KEY_SEARCH_ENGINE = "search_engine"
        const val KEY_DOWNLOAD_ACCELERATION = "download_acceleration"
        const val DEFAULT_TORRENT_CONNECTIONS = 200
        const val BALANCED_TORRENT_CONNECTIONS = 300
        const val FAST_TORRENT_CONNECTIONS = 450
        const val KEY_TORRENT_SEEDING = "torrent_seeding_enabled"
        const val KEY_TORRENT_RATIO_ENABLED = "torrent_seed_ratio_enabled"
        const val KEY_TORRENT_RATIO = "torrent_seed_ratio"
        const val KEY_TORRENT_TIME_ENABLED = "torrent_seed_time_enabled"
        const val KEY_TORRENT_TIME_MINUTES = "torrent_seed_time_minutes"
        const val DEFAULT_PROFILE = "default"
    }
}
