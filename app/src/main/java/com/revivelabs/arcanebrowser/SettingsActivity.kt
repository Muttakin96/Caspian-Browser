package com.revivelabs.arcanebrowser

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionDecision
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionType
import com.revivelabs.arcanebrowser.settings.BrowserPreferences
import com.revivelabs.arcanebrowser.settings.SearchEngine
import com.revivelabs.arcanebrowser.storage.BrowserPermissionStore

class SettingsActivity : AppCompatActivity() {
    private lateinit var preferences: BrowserPreferences
    private lateinit var permissionStore: BrowserPermissionStore
    private lateinit var searchValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = BrowserPreferences(this)
        permissionStore = (application as ArcaneApplication).browserPermissionStore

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
            contentDescription = getString(android.R.string.cancel)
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

        addSection(content, R.string.settings_browsing)
        searchValue = addRow(
            content,
            R.string.search_engine,
            preferences.searchEngine().displayName
        ) { showSearchEnginePicker() }

        addSection(content, R.string.settings_privacy)
        addRow(
            content,
            R.string.site_permissions,
            getString(R.string.settings_site_permissions_summary)
        ) { showSitePermissions() }

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (::searchValue.isInitialized) {
            searchValue.text = preferences.searchEngine().displayName
        }
    }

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
        val labels = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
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
        val chevron = TextView(this).apply {
            text = "›"
            textSize = 25f
            setTextColor(Color.rgb(133, 130, 146))
        }
        row.addView(chevron)
        parent.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        })
        return value
    }

    private fun showSearchEnginePicker() {
        val engines = SearchEngine.values()
        AlertDialog.Builder(this)
            .setTitle(R.string.search_engine)
            .setSingleChoiceItems(
                engines.map(SearchEngine::displayName).toTypedArray(),
                engines.indexOf(preferences.searchEngine())
            ) { dialog, index ->
                preferences.setSearchEngine(engines[index])
                searchValue.text = engines[index].displayName
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showSitePermissions() {
        val entries = permissionStore.entries("default")
        if (entries.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(R.string.site_permissions)
                .setMessage(R.string.site_permissions_empty)
                .setPositiveButton(android.R.string.ok, null)
                .show()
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
                            0 -> permissionStore.remove("default", entry.origin, entry.permission)
                            1 -> permissionStore.save(
                                "default", false, entry.origin,
                                setOf(entry.permission), BrowserPermissionDecision.ALLOW
                            )
                            2 -> permissionStore.save(
                                "default", false, entry.origin,
                                setOf(entry.permission), BrowserPermissionDecision.BLOCK
                            )
                        }
                        dialog.dismiss()
                        showSitePermissions()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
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
