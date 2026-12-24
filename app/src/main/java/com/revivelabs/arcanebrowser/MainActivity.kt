package com.revivelabs.arcanebrowser

import android.graphics.Color
import android.net.Uri
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Build
import android.content.Intent
import android.provider.Settings
import android.location.LocationManager
import android.content.pm.PackageManager
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.PopupMenu
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadAction
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserNavigationState
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionDecision
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserPermissionType
import com.revivelabs.arcanebrowser.engine.api.BrowserSession
import com.revivelabs.arcanebrowser.engine.api.BrowserSessionListener
import com.revivelabs.arcanebrowser.tabs.BrowserTab
import com.revivelabs.arcanebrowser.tabs.TabWorkspace
import com.revivelabs.arcanebrowser.settings.BrowserPreferences
import com.revivelabs.arcanebrowser.settings.SearchEngine
import com.revivelabs.arcanebrowser.storage.BrowserDataStore
import com.revivelabs.arcanebrowser.storage.DownloadFileStore
import com.revivelabs.arcanebrowser.storage.BrowserPermissionStore
import com.revivelabs.arcanebrowser.storage.SavedPage

class MainActivity : AppCompatActivity() {
    private lateinit var workspace: TabWorkspace
    private lateinit var sessions: BrowserSessionManager
    private lateinit var preferences: BrowserPreferences
    private lateinit var dataStore: BrowserDataStore
    private lateinit var permissionStore: BrowserPermissionStore
    private val permissionDialogs = mutableMapOf<String, AlertDialog>()
    private lateinit var downloadFileStore: DownloadFileStore
    private val downloadRecords = linkedMapOf<String, BrowserDownloadRecord>()
    private var normalDownloadSubscription: BrowserDownloadSubscription? = null
    private var privateDownloadSubscription: BrowserDownloadSubscription? = null
    private val chooseDownloadDestination =
        registerForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
            val app = application as ArcaneApplication
            val request = app.pendingDownloadRequest
            app.pendingDownloadRequest = null
            app.isPickingDownloadDestination = false
            if (request == null) return@registerForActivityResult
            if (uri == null) {
                request.cancel()
            } else {
                beginDownload(request, uri)
            }
        }
    private var pendingOsPermission: PendingWebsitePermission? = null
    private lateinit var browserScreen: View
    private lateinit var tabOverview: View
    private lateinit var tabGrid: GridLayout
    private lateinit var tabCount: TextView
    private lateinit var browserContent: FrameLayout
    private lateinit var homeContent: View
    private lateinit var recoveryContent: View
    private lateinit var addressInput: EditText
    private lateinit var backButton: ImageView
    private lateinit var forwardButton: ImageView
    private lateinit var reloadButton: ImageView
    private lateinit var pageProgress: ProgressBar
    private var activeSession: BrowserSession? = null
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val app = application as ArcaneApplication
        workspace = app.tabWorkspace
        sessions = app.browserSessions
        preferences = BrowserPreferences(this)
        dataStore = BrowserDataStore(this)
        downloadFileStore = DownloadFileStore(this)
        normalDownloadSubscription = sessions.observeDownloads(
            "default",
            false,
            BrowserDownloadObserver(::onProfileDownloadChanged)
        )
        sessions.getDownloads("default", false) { records ->
            records.forEach(::onProfileDownloadChanged)
        }
        permissionStore = app.browserPermissionStore
        browserScreen = findViewById(R.id.browser_screen)
        tabOverview = findViewById(R.id.tab_overview)
        tabGrid = findViewById(R.id.tab_grid)
        tabCount = findViewById(R.id.tab_count)
        browserContent = findViewById(R.id.browser_content)
        homeContent = findViewById(R.id.home_content)
        recoveryContent = findViewById(R.id.recovery_content)
        addressInput = findViewById(R.id.address_input)
        backButton = findViewById(R.id.back_button)
        forwardButton = findViewById(R.id.forward_button)
        reloadButton = findViewById(R.id.reload_button)
        pageProgress = findViewById(R.id.page_progress)

        findViewById<View>(R.id.tabs_button).setOnClickListener { showTabs() }
        findViewById<View>(R.id.menu_button).setOnClickListener { showBrowserMenu(it) }
        findViewById<View>(R.id.new_tab_button).setOnClickListener {
            workspace.createTab(isPrivate = false)
            showBrowser()
        }
        findViewById<View>(R.id.new_private_tab_button).setOnClickListener {
            workspace.createTab(isPrivate = true)
            synchronizePrivateContext()
            showBrowser()
        }
        backButton.setOnClickListener { activeSession?.goBack() }
        forwardButton.setOnClickListener { activeSession?.goForward() }
        reloadButton.setOnClickListener {
            val tab = workspace.selectedTab()
            if (tab.needsRecovery) recoverSelectedTab()
            else if (isLoading) activeSession?.stopLoading() else activeSession?.reload()
        }
        findViewById<View>(R.id.recover_page_button).setOnClickListener { recoverSelectedTab() }
        findViewById<View>(R.id.home_button).setOnClickListener { showHome() }
        addressInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                navigate(addressInput.text.toString())
                true
            } else {
                false
            }
        }
        addressInput.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) addressInput.post { addressInput.selectAll() }
        }

        synchronizePrivateContext()
        if (app.pendingDownloadRequest != null && !app.isPickingDownloadDestination) {
            showDownloadDestinationDialog(app.pendingDownloadRequest!!)
        }
        activateSelectedTab()
        renderTabCount()
    }

    override fun onResume() {
        super.onResume()
        if (::sessions.isInitialized) sessions.onHostResume()
    }

    override fun onPause() {
        if (::sessions.isInitialized) sessions.onHostPause()
        super.onPause()
    }

    override fun onDestroy() {
        normalDownloadSubscription?.close()
        privateDownloadSubscription?.close()
        if (::sessions.isInitialized) {
            if (isChangingConfigurations) {
                sessions.detachFromHost()
            } else if (isFinishing) {
                sessions.closeAll()
                workspace.clearPrivateTabs()
            }
        }
        permissionDialogs.values.forEach(AlertDialog::dismiss)
        permissionDialogs.clear()
        if (isFinishing && ::permissionStore.isInitialized) permissionStore.clearPrivateDecisions()
        if (::dataStore.isInitialized) dataStore.close()
        super.onDestroy()
    }

    private fun synchronizePrivateContext() {
        val hasPrivateTabs = workspace.allTabs().any(BrowserTab::isPrivate)
        if (!hasPrivateTabs) {
            privateDownloadSubscription?.close()
            privateDownloadSubscription = null
        }
        sessions.synchronizePrivateContext(
            hasPrivateTabs = hasPrivateTabs,
            activity = this
        )
        if (hasPrivateTabs && privateDownloadSubscription == null) {
            privateDownloadSubscription = sessions.observeDownloads(
                null,
                true,
                BrowserDownloadObserver(::onProfileDownloadChanged)
            )
        }
    }

    private fun activateSelectedTab() {
        val tab = workspace.selectedTab()
        synchronizePrivateContext()
        activeSession = sessions.activate(tab, this, createListener(tab.id))
        browserContent.removeView(activeSession!!.view)
        browserContent.removeView(recoveryContent)
        browserContent.removeView(homeContent)
        browserContent.addView(
            activeSession!!.view,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        browserContent.addView(recoveryContent)
        browserContent.addView(homeContent)
        addressInput.setText(tab.url.orEmpty())
        if (tab.needsRecovery) {
            activeSession!!.view.visibility = View.GONE
            recoveryContent.visibility = View.VISIBLE
            homeContent.visibility = View.GONE
            renderNavigationState(BrowserNavigationState(tab.url, false, false, false))
            return
        }
        recoveryContent.visibility = View.GONE
        renderNavigationState(BrowserNavigationState(
            url = tab.url,
            canGoBack = activeSession!!.canGoBack(),
            canGoForward = activeSession!!.canGoForward(),
            isLoading = false
        ))
        val hasPage = !tab.url.isNullOrBlank()
        activeSession!!.view.visibility = if (hasPage) View.VISIBLE else View.GONE
        homeContent.visibility = if (hasPage) View.GONE else View.VISIBLE
    }

    private fun createListener(tabId: String) = object : BrowserSessionListener {
        private fun currentTab(): BrowserTab? =
            if (workspace.selectedTab().id == tabId) workspace.allTabs().firstOrNull { it.id == tabId }
            else null

        override fun onDownloadRequested(request: BrowserDownloadRequest) {
            handleDownloadRequest(request)
        }

        override fun onRendererTerminated(status: String, errorCode: Int) {
            if (workspace.selectedTab().id == tabId) {
                isLoading = false
                activeSession?.view?.visibility = View.GONE
                recoveryContent.visibility = View.VISIBLE
                homeContent.visibility = View.GONE
                renderNavigationState(BrowserNavigationState(workspace.allTabs().firstOrNull { it.id == tabId }?.url, false, false, false))
            }
        }

        override fun onPermissionRequest(request: BrowserPermissionRequest) {
            val tab = currentTab()
            if (tab == null) {
                request.deny()
            } else {
                handleWebsitePermissionRequest(request, tab)
            }
        }

        override fun onPermissionRequestCanceled(requestId: String) {
            permissionDialogs.remove(requestId)?.dismiss()
            if (pendingOsPermission?.request?.id == requestId) {
                pendingOsPermission?.canceled = true
            }
        }

        override fun onNavigationStateChanged(state: BrowserNavigationState) {
            val tab = currentTab() ?: return
            workspace.updateTab(tabId, state.url, tab.title)
            renderNavigationState(state)
            if (state.url != null && addressInput.text.toString() != state.url) {
                addressInput.setText(state.url)
            }
            activeSession?.view?.visibility =
                if (state.url.isNullOrBlank()) View.GONE else View.VISIBLE
            homeContent.visibility =
                if (state.url.isNullOrBlank()) View.VISIBLE else View.GONE
        }

        override fun onPageTitleChanged(title: String?) {
            val tab = currentTab() ?: return
            workspace.updateTab(tabId, tab.url, title?.takeIf(String::isNotBlank) ?: tab.title)
        }

        override fun onLoadProgressChanged(progress: Int) {
            if (currentTab() != null) pageProgress.progress = progress.coerceIn(0, 100)
        }
        override fun onLoadStarted(url: String?) {
            if (currentTab() != null) {
                isLoading = true
                renderLoadingState()
                activeSession?.view?.visibility = View.VISIBLE
                homeContent.visibility = View.GONE
            }
        }
        override fun onLoadFinished(url: String?) {
            val tab = currentTab() ?: return
            isLoading = false
            pageProgress.progress = 100
            renderLoadingState()
            val finalUrl = url ?: tab.url
            workspace.updateTab(tabId, finalUrl, tab.title)
            if (!tab.isPrivate && !finalUrl.isNullOrBlank()) {
                dataStore.addVisit(tab.profileId ?: "default", finalUrl, tab.title)
            }
        }
        override fun onLoadFailed(url: String?, errorCode: Int, description: String?) {
            if (currentTab() != null) {
                isLoading = false
                renderLoadingState()
            }
        }
    }

    private fun navigate(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return
        val url = resolveDestination(value)
        navigateToUrl(url)
    }

    private fun resolveDestination(value: String): String {
        val normalized = value.lowercase()
        if (normalized.startsWith("https://") || normalized.startsWith("http://")) {
            return value
        }

        val candidate = "https://$value"
        val host = value.substringBefore('/').substringBefore('?').substringBefore('#')
        val hasDomainLikeHost = host.contains('.') ||
            host.substringBefore(':').equals("localhost", ignoreCase = true)

        return if (hasDomainLikeHost && Patterns.WEB_URL.matcher(candidate).matches()) {
            candidate
        } else {
            preferences.searchEngine().buildSearchUrl(value)
        }
    }

    private fun showBrowserMenu(anchor: View) {
        val tab = workspace.selectedTab()
        PopupMenu(this, anchor).apply {
            menu.add(R.string.bookmark_page).apply {
                isEnabled = !tab.isPrivate && !tab.url.isNullOrBlank()
                setOnMenuItemClickListener {
                    val saved = dataStore.addBookmark(
                        tab.profileId ?: "default",
                        tab.url.orEmpty(),
                        tab.title
                    )
                    Toast.makeText(
                        this@MainActivity,
                        if (saved) R.string.bookmark_saved else R.string.bookmark_exists,
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
            }
            menu.add(R.string.bookmarks).setOnMenuItemClickListener {
                showSavedPages(dataStore.bookmarks(tab.profileId ?: "default"), R.string.bookmarks)
                true
            }
            menu.add(R.string.history).setOnMenuItemClickListener {
                showSavedPages(dataStore.history(tab.profileId ?: "default"), R.string.history)
                true
            }
            menu.add(R.string.downloads).setOnMenuItemClickListener {
                showDownloads()
                true
            }
            menu.add(R.string.site_permissions).setOnMenuItemClickListener {
                showSitePermissions(tab.profileId, tab.isPrivate)
                true
            }
            menu.add(R.string.clear_history).setOnMenuItemClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(R.string.clear_history)
                    .setMessage(R.string.clear_history_confirmation)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.clear) { _, _ ->
                        dataStore.clearHistory(tab.profileId ?: "default")
                    }
                    .show()
                true
            }
            menu.add(R.string.search_engine).setOnMenuItemClickListener {
                showSearchEnginePicker()
                true
            }
            menu.add(R.string.location_access).setOnMenuItemClickListener {
                showLocationAccessSetup()
                true
            }
            show()
        }
    }


    private fun handleDownloadRequest(request: BrowserDownloadRequest) {
        val app = application as ArcaneApplication
        if (app.pendingDownloadRequest != null) {
            request.cancel()
            Toast.makeText(this, R.string.download_destination_busy, Toast.LENGTH_SHORT).show()
            return
        }
        app.pendingDownloadRequest = request
        showDownloadDestinationDialog(request)
    }

    private fun showDownloadDestinationDialog(request: BrowserDownloadRequest) {
        AlertDialog.Builder(this)
            .setTitle(R.string.download_title)
            .setMessage(request.suggestedName)
            .setItems(
                arrayOf(
                    getString(R.string.download_to_arcane_downloads),
                    getString(R.string.download_choose_location)
                )
            ) { _, choice ->
                val app = application as ArcaneApplication
                when (choice) {
                    0 -> {
                        app.pendingDownloadRequest = null
                        beginDownload(request, null)
                    }
                    1 -> {
                        app.isPickingDownloadDestination = true
                        chooseDownloadDestination.launch(request.suggestedName)
                    }
                    else -> {
                        app.pendingDownloadRequest = null
                        request.cancel()
                    }
                }
            }
            .setOnCancelListener {
                val app = application as ArcaneApplication
                if (app.pendingDownloadRequest === request) {
                    app.pendingDownloadRequest = null
                    request.cancel()
                }
            }
            .show()
    }

    private fun beginDownload(request: BrowserDownloadRequest, destination: Uri?) {
        val path = downloadFileStore.stagingPath(request.id, request.suggestedName)
        if (destination != null) runCatching {
            contentResolver.takePersistableUriPermission(destination, Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        downloadFileStore.rememberDestination(path, destination, request.suggestedName)
        request.allow(path)
        Toast.makeText(this, R.string.download_started, Toast.LENGTH_SHORT).show()
    }

    private fun onProfileDownloadChanged(record: BrowserDownloadRecord) {
        if (!record.isPrivate) downloadRecords[record.id] = record
        if (record.state == "CANCELED" && record.filePath.isNotBlank()) {
            downloadFileStore.discard(record.filePath)
            return
        }
        if (record.state != "COMPLETE" || record.filePath.isBlank()) return
        if (!downloadFileStore.hasRememberedDestination(record.filePath)) return
        val destination = downloadFileStore.rememberedDestination(record.filePath)
        publishCompletedDownload(
            record.filePath,
            downloadFileStore.rememberedFileName(record.filePath)
                ?: record.filePath.substringAfterLast('/'),
            record.mimeType,
            destination
        )
    }

    private fun publishCompletedDownload(
        stagingPath: String,
        fileName: String,
        mimeType: String,
        destination: Uri?
    ) {
        (application as ArcaneApplication).downloadExecutor.execute {
            val result = runCatching {
                if (destination == null) {
                    downloadFileStore.publishToDownloads(stagingPath, fileName, mimeType)
                } else {
                    downloadFileStore.publishToUri(stagingPath, destination)
                }
            }
            runOnUiThread {
                Toast.makeText(
                    this,
                    if (result.isSuccess) R.string.download_saved
                    else R.string.download_save_failed,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showDownloads() {
        val records = downloadRecords.values.toList().asReversed()
        if (records.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(R.string.downloads)
                .setMessage(R.string.downloads_empty)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.downloads)
            .setItems(records.map { record ->
                val name = downloadFileStore.rememberedFileName(record.filePath)
                    ?: record.filePath.substringAfterLast('/').ifBlank { record.url }
                val progress = if (record.totalBytes > 0) {
                    " · ${(record.receivedBytes * 100 / record.totalBytes).coerceIn(0, 100)}%"
                } else ""
                "$name\\n${record.state.lowercase().replace('_', ' ')}$progress"
            }.toTypedArray()) { _, index ->
                showDownloadActions(records[index])
            }
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showDownloadActions(record: BrowserDownloadRecord) {
        val actions = mutableListOf<Pair<String, BrowserDownloadAction>>()
        if (record.state == "IN_PROGRESS" && !record.isPaused) {
            actions += getString(R.string.download_pause) to BrowserDownloadAction.PAUSE
        }
        if (record.isPaused || record.canResume) {
            actions += getString(R.string.download_resume) to BrowserDownloadAction.RESUME
        }
        if (record.state == "IN_PROGRESS" || record.state == "INTERRUPTED") {
            actions += getString(R.string.download_cancel) to BrowserDownloadAction.CANCEL
        }
        if (record.state == "COMPLETE" || record.state == "CANCELED") {
            actions += getString(R.string.download_remove) to BrowserDownloadAction.REMOVE
        }
        if (actions.isEmpty()) return
        val name = downloadFileStore.rememberedFileName(record.filePath)
            ?: record.filePath.substringAfterLast('/').ifBlank { record.url }
        AlertDialog.Builder(this)
            .setTitle(name)
            .setItems(actions.map { it.first }.toTypedArray()) { _, index ->
                sessions.controlDownload(
                    record.profileId,
                    record.isPrivate,
                    record.id,
                    actions[index].second
                ) { changed ->
                    if (!changed) {
                        Toast.makeText(this, R.string.download_action_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showLocationAccessSetup() {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        if (!locationManager.isLocationEnabled) {
            AlertDialog.Builder(this)
                .setTitle(R.string.location_access)
                .setMessage(R.string.location_services_disabled)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.open_settings) { _, _ ->
                    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }
                .show()
            return
        }
        val hasLocationPermission =
            checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasLocationPermission) {
            Toast.makeText(this, R.string.location_access_ready, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.location_access)
            .setMessage(R.string.location_access_explanation)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.continue_label) { _, _ ->
                requestPermissions(
                    arrayOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    LOCATION_ACCESS_REQUEST
                )
            }
            .show()
    }

    private fun showSitePermissions(profileId: String?, isPrivate: Boolean) {
        val entries = permissionStore.entries(profileId, isPrivate)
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
                            0 -> permissionStore.remove(profileId, entry.origin, entry.permission, isPrivate)
                            1 -> permissionStore.save(
                                profileId, isPrivate, entry.origin,
                                setOf(entry.permission), BrowserPermissionDecision.ALLOW
                            )
                            2 -> permissionStore.save(
                                profileId, isPrivate, entry.origin,
                                setOf(entry.permission), BrowserPermissionDecision.BLOCK
                            )
                        }
                        dialog.dismiss()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showSavedPages(pages: List<SavedPage>, title: Int) {
        if (pages.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(if (title == R.string.history) R.string.history_empty else R.string.bookmarks_empty)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(pages.map { "${it.title}\n${it.url}" }.toTypedArray()) { _, index ->
                navigateToUrl(pages[index].url)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun navigateToUrl(url: String) {
        val tab = workspace.selectedTab()
        workspace.updateTab(tab.id, url, tab.title)
        addressInput.setText(url)
        recoveryContent.visibility = View.GONE
        homeContent.visibility = View.GONE
        if (tab.needsRecovery) {
            workspace.setNeedsRecovery(tab.id, false)
            sessions.closeTab(tab.id)
            activeSession = null
            activateSelectedTab()
            return
        }
        activeSession?.view?.visibility = View.VISIBLE
        isLoading = true
        pageProgress.progress = 0
        renderLoadingState()
        activeSession?.loadUrl(url)
    }

    private fun showSearchEnginePicker() {
        val engines = SearchEngine.values()
        val selectedIndex = engines.indexOf(preferences.searchEngine())
        AlertDialog.Builder(this)
            .setTitle(R.string.search_engine)
            .setSingleChoiceItems(
                engines.map(SearchEngine::displayName).toTypedArray(),
                selectedIndex
            ) { dialog, which ->
                preferences.setSearchEngine(engines[which])
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showHome() {
        val tab = workspace.selectedTab()
        workspace.updateTab(tab.id, null, "New tab")
        addressInput.setText("")
        isLoading = false
        renderLoadingState()
        recoveryContent.visibility = View.GONE
        if (tab.needsRecovery) {
            workspace.setNeedsRecovery(tab.id, false)
            sessions.closeTab(tab.id)
            activeSession = null
            activateSelectedTab()
        } else {
            activeSession?.view?.visibility = View.GONE
            homeContent.visibility = View.VISIBLE
        }
    }

    private fun recoverSelectedTab() {
        val tab = workspace.selectedTab()
        if (!tab.needsRecovery) return
        workspace.setNeedsRecovery(tab.id, false)
        sessions.closeTab(tab.id)
        activeSession = null
        recoveryContent.visibility = View.GONE
        activateSelectedTab()
    }

    private fun showTabs() {
        renderTabs()
        browserScreen.visibility = View.GONE
        tabOverview.visibility = View.VISIBLE
    }

    private fun showBrowser() {
        tabOverview.visibility = View.GONE
        browserScreen.visibility = View.VISIBLE
        activateSelectedTab()
        renderTabCount()
    }

    private fun closeTab(tab: BrowserTab) {
        sessions.closeTab(tab.id)
        workspace.closeTab(tab.id)
        synchronizePrivateContext()
        if (workspace.allTabs().none(BrowserTab::isPrivate)) permissionStore.clearPrivateDecisions()
        if (workspace.selectedTab().id != sessions.activeTabId()) {
            activateSelectedTab()
        }
        renderTabs()
        renderTabCount()
    }

    private fun renderTabs() {
        val tabs = workspace.allTabs()
        tabGrid.removeAllViews()
        tabGrid.columnCount = 2
        findViewById<TextView>(R.id.tab_overview_count).text = tabs.size.toString()

        tabs.forEach { tab ->
            val card = createTabCard(tab, tab.id == workspace.selectedTab().id)
            val params = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                height = resources.getDimensionPixelSize(R.dimen.tab_card_height)
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
            tabGrid.addView(card, params)
        }
    }

    private fun createTabCard(tab: BrowserTab, isSelected: Boolean): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(13), dp(12), dp(11), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.rgb(18, 19, 27))
                setStroke(dp(if (isSelected) 1.5f else 1f).toInt(),
                    if (isSelected) Color.rgb(112, 76, 158) else Color.rgb(31, 30, 41))
            }
            isClickable = true
            isFocusable = true
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val type = TextView(this).apply {
            text = if (tab.isPrivate) getString(R.string.private_tab_label) else getString(R.string.tabs_title)
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(if (tab.isPrivate) Color.rgb(177, 138, 232) else Color.rgb(133, 130, 146))
        }
        top.addView(type, LinearLayout.LayoutParams(0, dp(22), 1f))
        val close = TextView(this).apply {
            text = "×"
            contentDescription = getString(R.string.close_tab)
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(182, 178, 194))
            isClickable = true
            isFocusable = true
        }
        top.addView(close, LinearLayout.LayoutParams(dp(28), dp(28)))
        card.addView(top)

        val title = TextView(this).apply {
            text = tab.title
            textSize = 14f
            maxLines = 2
            setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL))
            setTextColor(Color.rgb(245, 243, 250))
            setPadding(0, dp(9), 0, 0)
        }
        card.addView(title)

        val address = TextView(this).apply {
            text = tab.url ?: getString(R.string.start_page_label)
            textSize = 11f
            maxLines = 2
            setTextColor(Color.rgb(133, 130, 146))
            setPadding(0, dp(5), 0, 0)
        }
        card.addView(address)

        card.setOnClickListener {
            workspace.selectTab(tab.id)
            showBrowser()
        }
        close.setOnClickListener { closeTab(tab) }
        return card
    }

    private fun renderTabCount() {
        tabCount.text = workspace.allTabs().size.toString()
    }

    private fun renderNavigationState(state: BrowserNavigationState) {
        backButton.isEnabled = state.canGoBack
        forwardButton.isEnabled = state.canGoForward
        backButton.alpha = if (state.canGoBack) 1f else 0.38f
        forwardButton.alpha = if (state.canGoForward) 1f else 0.38f
        isLoading = state.isLoading
        renderLoadingState()
    }

    private fun renderLoadingState() {
        reloadButton.setImageResource(
            if (isLoading) R.drawable.ic_stop else R.drawable.ic_refresh
        )
        reloadButton.contentDescription = getString(
            if (isLoading) R.string.stop_loading else R.string.reload
        )
        pageProgress.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (!isLoading) pageProgress.progress = 0
    }

    override fun onBackPressed() {
        if (tabOverview.visibility == View.VISIBLE) {
            showBrowser()
        } else if (activeSession?.canGoBack() == true) {
            activeSession?.goBack()
        } else {
            super.onBackPressed()
        }
    }


    private fun handleWebsitePermissionRequest(
        request: BrowserPermissionRequest,
        tab: BrowserTab
    ) {
        if (request.permissions.isEmpty()) {
            request.deny()
            return
        }
        val decisions = request.permissions.map {
            permissionStore.decision(tab.profileId, tab.isPrivate, request.origin, it)
        }
        if (decisions.any { it == BrowserPermissionDecision.BLOCK }) {
            request.deny()
            return
        }
        if (decisions.isNotEmpty() && decisions.all { it == BrowserPermissionDecision.ALLOW }) {
            grantWebsitePermission(request, tab, persist = false)
            return
        }

        val names = request.permissions.joinToString(", ") { permissionLabel(it) }
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.website_permission_title)
            .setMessage(getString(R.string.website_permission_message, request.origin, names))
            .setNegativeButton(R.string.permission_block) { _, _ ->
                permissionStore.save(
                    tab.profileId, tab.isPrivate, request.origin,
                    request.permissions, BrowserPermissionDecision.BLOCK
                )
                request.deny()
            }
            .setNeutralButton(R.string.permission_allow_once) { _, _ ->
                grantWebsitePermission(request, tab, persist = false)
            }
            .setPositiveButton(R.string.permission_always_allow) { _, _ ->
                grantWebsitePermission(request, tab, persist = true)
            }
            .create()
        dialog.setOnCancelListener { request.deny() }
        permissionDialogs[request.id] = dialog
        dialog.setOnDismissListener { permissionDialogs.remove(request.id) }
        dialog.show()
    }

    private fun grantWebsitePermission(
        request: BrowserPermissionRequest,
        tab: BrowserTab,
        persist: Boolean
    ) {
        if (pendingOsPermission != null) {
            request.deny()
            return
        }
        val missing = missingAndroidPermissions(request)
        if (missing.isEmpty()) {
            completeWebsitePermission(request, tab, persist)
        } else {
            pendingOsPermission = PendingWebsitePermission(request, tab, persist)
            requestPermissions(missing.toTypedArray(), WEBSITE_PERMISSION_REQUEST)
        }
    }

    private fun missingAndroidPermissions(
        request: BrowserPermissionRequest
    ): List<String> {
        val missing = mutableListOf<String>()
        request.permissions.forEach { permission ->
            when (permission) {
                BrowserPermissionType.CAMERA -> {
                    if (checkSelfPermission(android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        missing += android.Manifest.permission.CAMERA
                    }
                }
                BrowserPermissionType.MICROPHONE -> {
                    if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        missing += android.Manifest.permission.RECORD_AUDIO
                    }
                }
                BrowserPermissionType.GEOLOCATION -> {
                    val hasFine = checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (!hasFine && !hasCoarse) {
                        missing += android.Manifest.permission.ACCESS_FINE_LOCATION
                        missing += android.Manifest.permission.ACCESS_COARSE_LOCATION
                    }
                }
                BrowserPermissionType.NOTIFICATIONS -> {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) missing += android.Manifest.permission.POST_NOTIFICATIONS
                }
                BrowserPermissionType.NFC -> {
                    if (checkSelfPermission(android.Manifest.permission.NFC) != PackageManager.PERMISSION_GRANTED) {
                        missing += android.Manifest.permission.NFC
                    }
                }
                BrowserPermissionType.CLIPBOARD_READ,
                BrowserPermissionType.OTHER -> Unit
            }
        }
        return missing.distinct()
    }

    private fun completeWebsitePermission(
        request: BrowserPermissionRequest,
        tab: BrowserTab,
        persist: Boolean
    ) {
        if (persist) {
            permissionStore.save(
                tab.profileId, tab.isPrivate, request.origin,
                request.permissions, BrowserPermissionDecision.ALLOW
            )
        }
        request.grant()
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

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_ACCESS_REQUEST) {
            val granted = checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            Toast.makeText(
                this,
                if (granted) R.string.location_access_ready else R.string.location_access_denied,
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (requestCode != WEBSITE_PERMISSION_REQUEST) return
        val pending = pendingOsPermission ?: return
        pendingOsPermission = null
        if (pending.canceled) return
        if (missingAndroidPermissions(pending.request).isEmpty()) {
            completeWebsitePermission(pending.request, pending.tab, pending.persist)
        } else {
            pending.request.deny()
        }
    }

    private data class PendingWebsitePermission(
        val request: BrowserPermissionRequest,
        val tab: BrowserTab,
        val persist: Boolean,
        var canceled: Boolean = false
    )

    private companion object {
        const val WEBSITE_PERMISSION_REQUEST = 4207
        const val LOCATION_ACCESS_REQUEST = 4208
    }

    private fun dp(value: Number): Int =
        (value.toFloat() * resources.displayMetrics.density).toInt()
}
