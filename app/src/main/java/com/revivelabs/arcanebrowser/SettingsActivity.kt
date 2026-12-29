package com.revivelabs.caspianbrowser

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.format.DateFormat
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.CheckBox
import android.text.InputType
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.text.util.Linkify
import android.text.method.LinkMovementMethod
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.revivelabs.caspianbrowser.engine.api.BrowserCookie
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionDecision
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionType
import com.revivelabs.caspianbrowser.engine.api.BrowserSiteData
import com.revivelabs.caspianbrowser.profiles.BrowserProfile
import com.revivelabs.caspianbrowser.profiles.BrowserProfileStore
import com.revivelabs.caspianbrowser.settings.AppearancePalette
import com.revivelabs.caspianbrowser.settings.BrowserPreferences
import com.revivelabs.caspianbrowser.settings.DownloadAcceleration
import com.revivelabs.caspianbrowser.settings.SearchEngine
import com.revivelabs.caspianbrowser.storage.BrowserDataStore
import com.revivelabs.caspianbrowser.storage.BrowserPermissionStore
import java.util.Date

class SettingsActivity : AppCompatActivity() {
    private lateinit var preferences: BrowserPreferences
    private lateinit var permissionStore: BrowserPermissionStore
    private lateinit var profileStore: BrowserProfileStore
    private lateinit var profileValue: TextView
    private lateinit var searchValue: TextView
    private lateinit var customizeProfileValue: TextView
    private lateinit var appearanceValue: TextView
    private lateinit var accentValue: TextView
    private lateinit var toolbarValue: TextView
    private lateinit var downloadAccelerationValue: TextView
    private lateinit var torrentSeedingValue: TextView
    private lateinit var torrentLimitsValue: TextView
    private lateinit var protectionProfileValue: TextView
    private lateinit var protectionValue: TextView
    private lateinit var protectionExceptionsValue: TextView
    private var protectionProfileId = "default"
    private var customizeProfileId = "default"
    private lateinit var dataStore: BrowserDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as CaspianApplication
        preferences = BrowserPreferences(this)
        permissionStore = app.browserPermissionStore
        profileStore = app.profileStore
        customizeProfileId = profileStore.selectedProfileId()
        protectionProfileId = profileStore.selectedProfileId()
        dataStore = BrowserDataStore(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(8, 9, 14))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(20), dp(12))
        }
        val back = TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(Color.rgb(182, 178, 194))
            gravity = Gravity.CENTER
            contentDescription = getString(R.string.back)
            setOnClickListener { finish() }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(42), dp(44)))
        val title = TextView(this).apply {
            text = getString(R.string.settings_title)
            textSize = 21f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.rgb(245, 243, 250))
            setPadding(dp(8), 0, 0, 0)
        }
        header.addView(title)
        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(28))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        addSection(content, R.string.settings_profiles)
        profileValue = addRow(content, R.string.active_profile, selectedProfile().name) {
            showProfilePicker()
        }
        addRow(content, R.string.manage_profiles, getString(R.string.manage_profiles_summary)) {
            showProfileManager()
        }

        addSection(content, R.string.settings_appearance)
        customizeProfileValue = addRow(content, R.string.customize_profile, selectedCustomizationProfile().name) { showCustomizeProfilePicker() }
        appearanceValue = addRow(content, R.string.appearance_palette, preferences.appearancePalette(customizeProfileId).displayName) { showAppearancePicker() }
        accentValue = addRow(content, R.string.custom_accent, accentSummary()) { showAccentPicker() }

        addSection(content, R.string.settings_toolbar)
        toolbarValue = addRow(content, R.string.toolbar_options, toolbarSummary()) { showToolbarOptions() }

        addSection(content, R.string.settings_browsing)
        searchValue = addRow(
            content, R.string.search_engine,
            preferences.searchEngine(profileStore.selectedProfileId()).displayName
        ) { showSearchEnginePicker() }

        addSection(content, R.string.settings_downloads)
        downloadAccelerationValue = addRow(
            content, R.string.download_acceleration,
            downloadAccelerationSummary()
        ) { showDownloadAccelerationPicker() }

        addSection(content, R.string.settings_torrents)
        torrentSeedingValue = addRow(content, R.string.torrent_seeding, torrentSeedingSummary()) {
            preferences.setTorrentSeedingEnabled(!preferences.torrentSeedingEnabled())
            refreshTorrentRows()
        }
        torrentLimitsValue = addRow(content, R.string.torrent_seeding_limits, torrentLimitsSummary()) {
            showTorrentSeedingLimits()
        }

        addSection(content, R.string.settings_privacy)
        protectionProfileValue = addRow(content, R.string.protection_profile, selectedProtectionProfileName()) {
            showProtectionProfilePicker()
        }
        protectionValue = addRow(content, R.string.ads_trackers_protection, protectionSummary()) {
            preferences.setAdBlockingEnabled(!preferences.adBlockingEnabled(protectionProfileId), protectionProfileId)
            refreshProtectionRows()
        }
        protectionExceptionsValue = addRow(content, R.string.protection_exceptions, protectionExceptionsSummary()) {
            showProtectionExceptions()
        }
        addRow(
            content, R.string.site_data,
            getString(R.string.site_data_summary)
        ) { showSiteData() }
        addRow(
            content, R.string.site_permissions,
            getString(R.string.settings_site_permissions_summary)
        ) { showSitePermissions() }
        addRow(
            content, R.string.filter_list_credits,
            getString(R.string.filter_list_credits_summary)
        ) { showFilterListCredits() }

        setContentView(root)
        BrowserMotion.enter(root)
    }

    override fun onResume() {
        super.onResume()
        if (::searchValue.isInitialized) {
            searchValue.text = preferences.searchEngine(profileStore.selectedProfileId()).displayName
            profileValue.text = selectedProfile().name
            refreshCustomizationRows()
            refreshProtectionRows()
            refreshTorrentRows()
        }
    }

    override fun onDestroy() {
        if (::dataStore.isInitialized) dataStore.close()
        super.onDestroy()
    }

    private fun selectedProfile(): BrowserProfile =
        profileStore.profiles().first { it.id == profileStore.selectedProfileId() }

    private fun addSection(parent: LinearLayout, label: Int) {
        val heading = TextView(this).apply {
            text = getString(label).uppercase()
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(149, 98, 216))
            setPadding(dp(3), dp(18), 0, dp(9))
        }
        parent.addView(heading)
    }

    private fun addRow(
        parent: LinearLayout,
        titleRes: Int,
        summary: String,
        action: () -> Unit
    ): TextView {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(13), dp(14), dp(13))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.rgb(18, 19, 27))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply {
            text = getString(titleRes)
            textSize = 15f
            setTextColor(Color.rgb(245, 243, 250))
        }
        val value = TextView(this).apply {
            text = summary
            textSize = 12f
            setTextColor(Color.rgb(133, 130, 146))
            setPadding(0, dp(4), 0, 0)
        }
        labels.addView(title)
        labels.addView(value)
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply {
            text = "›"
            textSize = 25f
            setTextColor(Color.rgb(133, 130, 146))
        })
        parent.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        })
        return value
    }

    private fun showProfilePicker() {
        val profiles = profileStore.profiles()
        AlertDialog.Builder(this)
            .setTitle(R.string.active_profile)
            .setSingleChoiceItems(
                profiles.map(BrowserProfile::name).toTypedArray(),
                profiles.indexOfFirst { it.id == profileStore.selectedProfileId() }
            ) { dialog, index ->
                profileStore.select(profiles[index].id)
                profileValue.text = profiles[index].name
                searchValue.text = preferences.searchEngine(profiles[index].id).displayName
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun showProfileManager() {
        val profiles = profileStore.profiles()
        val labels = profiles.map { profile ->
            if (profile.isDefault) "${profile.name} · Default" else profile.name
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.manage_profiles)
            .setItems(labels) { _, index -> showProfileActions(profiles[index]) }
            .setPositiveButton(R.string.create_profile) { _, _ -> promptProfileName(null) }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun showProfileActions(profile: BrowserProfile) {
        if (profile.isDefault) {
            AlertDialog.Builder(this)
                .setTitle(profile.name)
                .setMessage(R.string.default_profile_protected)
                .setPositiveButton(android.R.string.ok, null)
                .showWithMotion()
            return
        }
        val actions = arrayOf(
            getString(R.string.rename_profile), getString(R.string.delete_profile)
        )
        AlertDialog.Builder(this)
            .setTitle(profile.name)
            .setItems(actions) { _, index ->
                if (index == 0) promptProfileName(profile)
                else confirmDeleteProfile(profile)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun promptProfileName(profile: BrowserProfile?) {
        val field = EditText(this).apply {
            setSingleLine(true)
            setText(profile?.name.orEmpty())
            hint = getString(R.string.profile_name_hint)
        }
        AlertDialog.Builder(this)
            .setTitle(if (profile == null) R.string.create_profile else R.string.rename_profile)
            .setView(field)
            .setPositiveButton(R.string.save) { _, _ ->
                val saved = if (profile == null) {
                    profileStore.create(field.text.toString()) != null
                } else {
                    profileStore.rename(profile.id, field.text.toString())
                }
                if (!saved) {
                    Toast.makeText(this, R.string.profile_name_invalid, Toast.LENGTH_SHORT).show()
                }
                refreshProfileLabels()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun confirmDeleteProfile(profile: BrowserProfile) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_profile)
            .setMessage(getString(R.string.delete_profile_confirmation, profile.name))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> deleteProfile(profile) }
            .showWithMotion()
    }

    private fun deleteProfile(profile: BrowserProfile) {
        val app = application as CaspianApplication
        if (app.tabWorkspace.allTabs().any { !it.isPrivate && it.profileId == profile.id } ||
            app.downloadCoordinator.hasUnfinishedDownloads(profile.id)
        ) {
            Toast.makeText(this, R.string.profile_in_use, Toast.LENGTH_LONG).show()
            return
        }
        if (!app.nativeHttpDownloads.blockProfileAndDrain(profile.id)) {
            Toast.makeText(this, R.string.profile_delete_failed, Toast.LENGTH_LONG).show()
            return
        }
        if (app.downloadCoordinator.hasUnfinishedDownloads(profile.id)) {
            app.nativeHttpDownloads.unblockProfile(profile.id)
            Toast.makeText(this, R.string.profile_in_use, Toast.LENGTH_LONG).show()
            return
        }
        val deletedNow = runCatching { app.browserSessions.deleteProfile(profile.id) }
            .getOrElse {
                app.nativeHttpDownloads.unblockProfile(profile.id)
                Toast.makeText(this, R.string.profile_delete_failed, Toast.LENGTH_LONG).show()
                return
            }
        if (!profileStore.remove(profile.id)) {
            app.nativeHttpDownloads.unblockProfile(profile.id)
            return
        }
        app.downloadCoordinator.removeProfile(profile.id)
        preferences.removeProfile(profile.id)
        permissionStore.deleteProfile(profile.id)
        dataStore.deleteProfile(profile.id)
        refreshProfileLabels()
        Toast.makeText(
            this,
            if (deletedNow) R.string.profile_deleted else R.string.profile_delete_deferred,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun refreshProfileLabels() {
        profileValue.text = selectedProfile().name
        searchValue.text = preferences.searchEngine(profileStore.selectedProfileId()).displayName
        refreshProtectionRows()
    }

    private fun showSearchEnginePicker() {
        val profileId = profileStore.selectedProfileId()
        val engines = SearchEngine.values()
        AlertDialog.Builder(this)
            .setTitle(R.string.search_engine)
            .setSingleChoiceItems(
                engines.map(SearchEngine::displayName).toTypedArray(),
                engines.indexOf(preferences.searchEngine(profileId))
            ) { dialog, index ->
                preferences.setSearchEngine(engines[index], profileId)
                searchValue.text = engines[index].displayName
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun showSiteData() {
        val profileId = profileStore.selectedProfileId()
        (application as CaspianApplication).browserSessions.listSiteData(profileId) { sites ->
            if (sites.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.site_data)
                    .setMessage(R.string.site_data_empty)
                    .setPositiveButton(android.R.string.ok, null)
                    .showWithMotion()
                return@listSiteData
            }
            showSiteDataList(profileId, sites)
        }
    }

    private fun showSiteDataList(profileId: String, sites: List<BrowserSiteData>) {
        val labels = sites.map { site ->
            "${site.site}\n${formatStorageSize(site.storageBytes)} · ${getString(R.string.site_data_cookie_count, site.cookieCount)}"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.site_data)
            .setItems(labels) { _, index ->
                showSiteDataActions(profileId, sites[index])
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun showSiteDataActions(profileId: String, site: BrowserSiteData) {
        val actions = arrayOf(getString(R.string.view_cookies), getString(R.string.clear_site_data))
        AlertDialog.Builder(this)
            .setTitle(site.site)
            .setItems(actions) { _, index ->
                if (index == 0) showSiteCookies(profileId, site.site)
                else confirmClearSiteData(profileId, site.site)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun confirmClearSiteData(profileId: String, site: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.clear_site_data)
            .setMessage(getString(R.string.clear_site_data_confirmation, site))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.clear) { _, _ ->
                (application as CaspianApplication).browserSessions.clearSiteData(profileId, site) {
                    Toast.makeText(this, R.string.site_data_cleared, Toast.LENGTH_SHORT).show()
                    showSiteData()
                }
            }
            .showWithMotion()
    }

    private fun showSiteCookies(profileId: String, site: String) {
        (application as CaspianApplication).browserSessions.listCookies(profileId, site) { cookies ->
            if (cookies.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.site_cookies)
                    .setMessage(R.string.site_cookies_empty)
                    .setPositiveButton(android.R.string.ok, null)
                    .showWithMotion()
                return@listCookies
            }
            showCookieList(profileId, site, cookies)
        }
    }

    private fun showCookieList(profileId: String, site: String, cookies: List<BrowserCookie>) {
        val labels = cookies.map { cookie ->
            "${cookie.name}\n${cookie.domain}${cookie.path} · ${cookie.sameSite}" +
                (if (cookie.isHttpOnly) " · HttpOnly" else "") +
                (if (cookie.isSecure) " · Secure" else "") +
                (if (cookie.expiresAtMillis == 0L) " · Session" else " · ${getString(R.string.cookie_expires, DateFormat.getDateFormat(this).format(Date(cookie.expiresAtMillis)))}")
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.site_cookies)
            .setItems(labels) { _, index ->
                val cookie = cookies[index]
                AlertDialog.Builder(this)
                    .setTitle(R.string.remove_cookie)
                    .setMessage(getString(R.string.remove_cookie_confirmation, cookie.name, site))
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.remove) { _, _ ->
                        (application as CaspianApplication).browserSessions.deleteCookie(
                            profileId, site, cookie
                        ) { removed ->
                            Toast.makeText(
                                this,
                                getString(R.string.cookies_removed, removed),
                                Toast.LENGTH_SHORT
                            ).show()
                            showSiteCookies(profileId, site)
                        }
                    }
                    .showWithMotion()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun formatStorageSize(bytes: Long): String = when {
        bytes < 1024L -> getString(R.string.site_data_bytes, bytes)
        bytes < 1024L * 1024L -> getString(R.string.site_data_kilobytes, bytes / 1024.0)
        else -> getString(R.string.site_data_megabytes, bytes / (1024.0 * 1024.0))
    }

    private fun showFilterListCredits() {
        val message = TextView(this).apply {
            text = getString(R.string.filter_list_credits_message)
            textSize = 14f
            setTextColor(Color.rgb(182, 178, 194))
            setLinkTextColor(Color.rgb(177, 138, 232))
            autoLinkMask = Linkify.WEB_URLS
            movementMethod = LinkMovementMethod.getInstance()
            setPadding(dp(22), dp(12), dp(22), dp(12))
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.filter_list_credits)
            .setView(message)
            .setPositiveButton(android.R.string.ok, null)
            .showWithMotion()
    }

    private fun showSitePermissions() {
        val profileId = profileStore.selectedProfileId()
        val entries = permissionStore.entries(profileId)
        if (entries.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(R.string.site_permissions)
                .setMessage(R.string.site_permissions_empty)
                .setPositiveButton(android.R.string.ok, null)
                .showWithMotion()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.site_permissions)
            .setItems(entries.map {
                "${it.origin}\n${permissionLabel(it.permission)} · ${it.decision.name}"
            }.toTypedArray()) { _, index ->
                val entry = entries[index]
                val options = arrayOf(
                    getString(R.string.permission_ask),
                    getString(R.string.permission_always_allow),
                    getString(R.string.permission_block)
                )
                val selected = when (entry.decision) {
                    BrowserPermissionDecision.ALLOW -> 1
                    BrowserPermissionDecision.BLOCK -> 2
                }
                AlertDialog.Builder(this)
                    .setTitle("${entry.origin} · ${permissionLabel(entry.permission)}")
                    .setSingleChoiceItems(options, selected) { dialog, choice ->
                        when (choice) {
                            0 -> permissionStore.remove(profileId, entry.origin, entry.permission)
                            1 -> permissionStore.save(
                                profileId, false, entry.origin,
                                setOf(entry.permission), BrowserPermissionDecision.ALLOW
                            )
                            2 -> permissionStore.save(
                                profileId, false, entry.origin,
                                setOf(entry.permission), BrowserPermissionDecision.BLOCK
                            )
                        }
                        dialog.dismiss()
                        showSitePermissions()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .showWithMotion()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }


    private fun torrentSeedingSummary(): String =
        getString(if (preferences.torrentSeedingEnabled()) R.string.torrent_seeding_enabled else R.string.torrent_seeding_disabled)

    private fun torrentLimitsSummary(): String {
        val parts = mutableListOf<String>()
        if (preferences.torrentSeedRatioEnabled()) {
            parts += getString(R.string.torrent_seed_ratio_summary, preferences.torrentSeedRatioLimit())
        }
        if (preferences.torrentSeedTimeEnabled()) {
            parts += getString(R.string.torrent_seed_time_summary, preferences.torrentSeedTimeLimitMinutes())
        }
        return parts.joinToString(" · ").ifBlank { getString(R.string.torrent_no_seed_limit) }
    }

    private fun refreshTorrentRows() {
        if (!::torrentSeedingValue.isInitialized) return
        torrentSeedingValue.text = torrentSeedingSummary()
        torrentLimitsValue.text = torrentLimitsSummary()
    }

    private fun showTorrentSeedingLimits() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), dp(4))
        }
        val ratioEnabled = CheckBox(this).apply {
            text = getString(R.string.torrent_seed_ratio_enabled)
            isChecked = preferences.torrentSeedRatioEnabled()
            setTextColor(Color.rgb(245, 243, 250))
        }
        val ratioValue = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
            hint = getString(R.string.torrent_seed_ratio_hint)
            setText(preferences.torrentSeedRatioLimit().toString())
        }
        val timeEnabled = CheckBox(this).apply {
            text = getString(R.string.torrent_seed_time_enabled)
            isChecked = preferences.torrentSeedTimeEnabled()
            setTextColor(Color.rgb(245, 243, 250))
        }
        val timeValue = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            hint = getString(R.string.torrent_seed_time_hint)
            setText(preferences.torrentSeedTimeLimitMinutes().toString())
        }
        content.addView(ratioEnabled)
        content.addView(ratioValue)
        content.addView(timeEnabled)
        content.addView(timeValue)
        AlertDialog.Builder(this)
            .setTitle(R.string.torrent_seeding_limits)
            .setView(content)
            .setPositiveButton(R.string.save) { _, _ ->
                val ratio = ratioValue.text.toString().toFloatOrNull()
                val minutes = timeValue.text.toString().toIntOrNull()
                if ((!ratioEnabled.isChecked && !timeEnabled.isChecked) ||
                    (ratioEnabled.isChecked && (ratio == null || ratio !in 0.1f..10.0f)) ||
                    (timeEnabled.isChecked && (minutes == null || minutes !in 1..1440))
                ) {
                    Toast.makeText(this, R.string.torrent_seed_limits_invalid, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                preferences.setTorrentSeedRatioEnabled(ratioEnabled.isChecked)
                preferences.setTorrentSeedTimeEnabled(timeEnabled.isChecked)
                if (ratio != null) preferences.setTorrentSeedRatioLimit(ratio)
                if (minutes != null) preferences.setTorrentSeedTimeLimitMinutes(minutes)
                refreshTorrentRows()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun selectedProtectionProfileName(): String {
        val profiles = profileStore.profiles()
        if (profiles.none { it.id == protectionProfileId }) protectionProfileId = profileStore.selectedProfileId()
        return profiles.first { it.id == protectionProfileId }.name
    }

    private fun protectionSummary(): String =
        getString(if (preferences.adBlockingEnabled(protectionProfileId)) R.string.protection_enabled else R.string.protection_disabled)

    private fun protectionExceptionsSummary(): String =
        getString(R.string.protection_exception_count, preferences.adBlockExceptions(protectionProfileId).size)

    private fun refreshProtectionRows() {
        if (!::protectionValue.isInitialized) return
        protectionProfileValue.text = selectedProtectionProfileName()
        protectionValue.text = protectionSummary()
        protectionExceptionsValue.text = protectionExceptionsSummary()
    }

    private fun showProtectionProfilePicker() {
        val profiles = profileStore.profiles()
        AlertDialog.Builder(this).setTitle(R.string.protection_profile)
            .setSingleChoiceItems(profiles.map(BrowserProfile::name).toTypedArray(), profiles.indexOfFirst { it.id == protectionProfileId }) { dialog, index ->
                protectionProfileId = profiles[index].id
                refreshProtectionRows()
                dialog.dismiss()
            }.setNegativeButton(android.R.string.cancel, null).showWithMotion()
    }

    private fun showProtectionExceptions() {
        val sites = preferences.adBlockExceptions(protectionProfileId).sorted()
        if (sites.isEmpty()) {
            AlertDialog.Builder(this).setTitle(R.string.protection_exceptions)
                .setMessage(R.string.protection_exceptions_empty)
                .setPositiveButton(android.R.string.ok, null).showWithMotion()
            return
        }
        AlertDialog.Builder(this).setTitle(R.string.protection_exceptions)
            .setItems(sites.toTypedArray()) { _, index ->
                val site = sites[index]
                AlertDialog.Builder(this).setTitle(R.string.remove_protection_exception)
                    .setMessage(site)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.remove) { _, _ ->
                        preferences.setAdBlockExceptions(
                            preferences.adBlockExceptions(protectionProfileId) - site,
                            protectionProfileId
                        )
                        refreshProtectionRows()
                    }.showWithMotion()
            }.setNegativeButton(android.R.string.cancel, null).showWithMotion()
    }

    private fun downloadAccelerationSummary(): String = when (preferences.downloadAcceleration()) {
        DownloadAcceleration.OFF -> getString(R.string.download_acceleration_off)
        DownloadAcceleration.BALANCED -> getString(R.string.download_acceleration_balanced)
        DownloadAcceleration.FAST -> getString(R.string.download_acceleration_fast)
    }

    private fun showDownloadAccelerationPicker() {
        val modes = DownloadAcceleration.values()
        val labels = arrayOf(
            getString(R.string.download_acceleration_off),
            getString(R.string.download_acceleration_balanced),
            getString(R.string.download_acceleration_fast)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.download_acceleration)
            .setSingleChoiceItems(labels, modes.indexOf(preferences.downloadAcceleration())) { dialog, index ->
                preferences.setDownloadAcceleration(modes[index])
                (application as CaspianApplication).torrentEngine.applyDownloadAcceleration()
                downloadAccelerationValue.text = downloadAccelerationSummary()
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun selectedCustomizationProfile(): BrowserProfile =
        profileStore.profiles().firstOrNull { it.id == customizeProfileId } ?: profileStore.profiles().first()

    private fun accentSummary(): String =
        preferences.customAccentColor(customizeProfileId)?.let { String.format("#%06X", 0xFFFFFF and it) }
            ?: getString(R.string.accent_from_palette)

    private fun toolbarSummary(): String =
        getString(if (preferences.showHomeButton(customizeProfileId)) R.string.toolbar_home_visible else R.string.toolbar_home_hidden) +
            " · " + getString(if (preferences.compactToolbar(customizeProfileId)) R.string.toolbar_compact else R.string.toolbar_comfortable)

    private fun refreshCustomizationRows() {
        if (!::customizeProfileValue.isInitialized) return
        if (profileStore.profiles().none { it.id == customizeProfileId }) customizeProfileId = profileStore.selectedProfileId()
        customizeProfileValue.text = selectedCustomizationProfile().name
        appearanceValue.text = preferences.appearancePalette(customizeProfileId).displayName
        accentValue.text = accentSummary()
        toolbarValue.text = toolbarSummary()
    }

    private fun showCustomizeProfilePicker() {
        val profiles = profileStore.profiles()
        AlertDialog.Builder(this).setTitle(R.string.customize_profile)
            .setSingleChoiceItems(profiles.map(BrowserProfile::name).toTypedArray(), profiles.indexOfFirst { it.id == customizeProfileId }) { dialog, index ->
                customizeProfileId = profiles[index].id
                refreshCustomizationRows()
                dialog.dismiss()
            }.setNegativeButton(android.R.string.cancel, null).showWithMotion()
    }

    private fun showAppearancePicker() {
        val palettes = AppearancePalette.values()
        AlertDialog.Builder(this).setTitle(R.string.appearance_palette)
            .setSingleChoiceItems(palettes.map(AppearancePalette::displayName).toTypedArray(), palettes.indexOf(preferences.appearancePalette(customizeProfileId))) { dialog, index ->
                preferences.setAppearancePalette(palettes[index], customizeProfileId)
                refreshCustomizationRows()
                dialog.dismiss()
            }.setNegativeButton(android.R.string.cancel, null).showWithMotion()
    }

    private fun showAccentPicker() {
        val field = EditText(this).apply {
            setSingleLine(true)
            hint = "#9562D8"
            preferences.customAccentColor(customizeProfileId)?.let { setText(String.format("#%06X", 0xFFFFFF and it)) }
        }
        AlertDialog.Builder(this).setTitle(R.string.custom_accent).setMessage(R.string.custom_accent_hint)
            .setView(field)
            .setNeutralButton(R.string.use_palette_accent) { _, _ ->
                preferences.setCustomAccentColor(null, customizeProfileId)
                refreshCustomizationRows()
            }
            .setPositiveButton(R.string.save) { _, _ ->
                val raw = field.text.toString().trim()
                val color = if (Regex("^#?[0-9A-Fa-f]{6}$").matches(raw)) {
                    runCatching { Color.parseColor(if (raw.startsWith("#")) raw else "#$raw") }.getOrNull()
                } else null
                if (color == null) Toast.makeText(this, R.string.invalid_accent, Toast.LENGTH_SHORT).show()
                else {
                    preferences.setCustomAccentColor(color, customizeProfileId)
                    refreshCustomizationRows()
                }
            }.setNegativeButton(android.R.string.cancel, null).showWithMotion()
    }

    private fun showToolbarOptions() {
        val labels = arrayOf(getString(R.string.toolbar_show_home), getString(R.string.toolbar_compact))
        val checked = booleanArrayOf(preferences.showHomeButton(customizeProfileId), preferences.compactToolbar(customizeProfileId))
        AlertDialog.Builder(this).setTitle(R.string.toolbar_options)
            .setMultiChoiceItems(labels, checked) { _, which, selected -> checked[which] = selected }
            .setPositiveButton(R.string.save) { _, _ ->
                preferences.setShowHomeButton(checked[0], customizeProfileId)
                preferences.setCompactToolbar(checked[1], customizeProfileId)
                refreshCustomizationRows()
            }.setNegativeButton(android.R.string.cancel, null).showWithMotion()
    }

    private fun permissionLabel(permission: BrowserPermissionType): String =
        when (permission) {
            BrowserPermissionType.CAMERA -> getString(R.string.permission_camera)
            BrowserPermissionType.CLIPBOARD_READ -> getString(R.string.permission_clipboard)
            BrowserPermissionType.GEOLOCATION -> getString(R.string.permission_location)
            BrowserPermissionType.MICROPHONE -> getString(R.string.permission_microphone)
            BrowserPermissionType.NFC -> getString(R.string.permission_nfc)
            BrowserPermissionType.NOTIFICATIONS -> getString(R.string.permission_notifications)
            BrowserPermissionType.OTHER -> getString(R.string.permission_other)
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
