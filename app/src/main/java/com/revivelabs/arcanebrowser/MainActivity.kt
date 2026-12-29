package com.revivelabs.caspianbrowser

import android.graphics.Color
import android.net.Uri
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.content.res.Configuration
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
import androidx.lifecycle.Lifecycle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.revivelabs.caspianbrowser.engine.BrowserSessionManager
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadAction
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.caspianbrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.caspianbrowser.downloads.BrowserDownloadCoordinator
import com.revivelabs.caspianbrowser.downloads.TorrentTransferScheduler
import com.revivelabs.caspianbrowser.engine.api.BrowserNavigationState
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionDecision
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionRequest
import com.revivelabs.caspianbrowser.engine.api.BrowserPermissionType
import com.revivelabs.caspianbrowser.engine.api.BrowserSession
import com.revivelabs.caspianbrowser.engine.api.BrowserSessionListener
import com.revivelabs.caspianbrowser.tabs.BrowserTab
import com.revivelabs.caspianbrowser.tabs.TabWorkspace
import com.revivelabs.caspianbrowser.settings.BrowserPreferences
import com.revivelabs.caspianbrowser.storage.BrowserDataStore
import com.revivelabs.caspianbrowser.storage.BrowserPermissionStore
import com.revivelabs.caspianbrowser.storage.SavedPage

class MainActivity : AppCompatActivity() {
    private lateinit var workspace: TabWorkspace
    private lateinit var sessions: BrowserSessionManager
    private lateinit var preferences: BrowserPreferences
    private lateinit var dataStore: BrowserDataStore
    private lateinit var permissionStore: BrowserPermissionStore
    private val permissionDialogs = mutableMapOf<String, AlertDialog>()
    private val permissionDialogTabIds = mutableMapOf<String, String>()
    private lateinit var downloadCoordinator: BrowserDownloadCoordinator
    private var pendingDownloadDialog: AlertDialog? = null
    private val chooseDownloadDestination =
        registerForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
            val app = application as CaspianApplication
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
    private val chooseTorrentFile =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) importTorrentFile(uri)
        }
    private val chooseTorrentDestination =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            val app = application as CaspianApplication
            val torrentId = app.pendingTorrentDestinationId
            app.pendingTorrentDestinationId = null
            if (uri != null && torrentId != null) {
                runCatching { app.torrentStore.setDestinationTree(torrentId, uri) }
                    .onSuccess {
                        val record = app.torrentStore.records().firstOrNull { it.id == torrentId }
                        if (record != null && (
                                record.state in setOf("COMPLETED", "SEEDING", "FINISHED") ||
                                    (record.totalBytes > 0L && record.downloadedBytes >= record.totalBytes)
                            )
                        ) {
                            app.torrentEngine.publishNow(torrentId)
                        }
                        Toast.makeText(this, R.string.torrent_destination_saved, Toast.LENGTH_SHORT).show()
                    }
                    .onFailure {
                        Toast.makeText(this, R.string.download_save_failed, Toast.LENGTH_SHORT).show()
                    }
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
    private lateinit var bottomToolbar: View
    private lateinit var homeButton: ImageView
    private var activeSession: BrowserSession? = null
    private var isLoading = false
    private var isSplitRendered = false
    private val splitSessions = mutableMapOf<String, BrowserSession>()
    private val splitPaneHomeViews = mutableMapOf<String, View>()
    private val splitPaneRecoveryViews = mutableMapOf<String, View>()
    private val splitPaneHeaders = mutableMapOf<String, TextView>()
    private val splitLoadingStates = mutableMapOf<String, Boolean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val app = application as CaspianApplication
        workspace = app.tabWorkspace
        sessions = app.browserSessions
        preferences = BrowserPreferences(this)
        dataStore = BrowserDataStore(this)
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
        bottomToolbar = findViewById(R.id.bottom_toolbar)
        homeButton = findViewById(R.id.home_button)

        findViewById<View>(R.id.tabs_button).setOnClickListener { showTabs() }
        findViewById<View>(R.id.menu_button).setOnClickListener { showBrowserMenu(it) }
        findViewById<View>(R.id.new_tab_button).setOnClickListener {
            if (workspace.splitTabIds() != null || isSplitRendered) exitSplitView()
            workspace.createTab(isPrivate = false, profileId = (application as CaspianApplication).profileStore.selectedProfileId())
            showBrowser()
        }
        findViewById<View>(R.id.new_private_tab_button).setOnClickListener {
            if (workspace.splitTabIds() != null || isSplitRendered) exitSplitView()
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

        if (workspace.splitTabIds() != null && workspace.allTabs().none(BrowserTab::isPrivate)) {
            renderSplitView()
        } else {
            activateSelectedTab()
        }
        downloadCoordinator = app.downloadCoordinator
        downloadCoordinator.setPrivateContextActive(
            workspace.allTabs().any(BrowserTab::isPrivate)
        )
        val savedTorrents = app.torrentStore.records()
        if (savedTorrents.any { it.state !in setOf("COMPLETED", "PAUSED", "ERROR") }) {
            app.torrentEngine.start()
        }
        if (app.pendingDownloadRequest != null && !app.isPickingDownloadDestination) {
            showDownloadDestinationDialog(app.pendingDownloadRequest!!)
        }
        renderTabCount()
        if (savedInstanceState == null) handleIncomingTorrentIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingTorrentIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (::sessions.isInitialized) sessions.onHostResume()
        if (::workspace.isInitialized) applyProfileCustomization()
        if (::workspace.isInitialized && activeSession != null) applyContentProtectionPreferences()
        val app = application as CaspianApplication
        if (app.torrentStore.records().any {
                it.state in setOf("QUEUED", "ADDING", "DOWNLOADING") ||
                    (it.state in setOf("SEEDING", "FINISHED") && preferences.torrentSeedingEnabled())
            }) {
            TorrentTransferScheduler.schedule(this)
        }
    }

    override fun onPause() {
        if (::sessions.isInitialized) sessions.onHostPause()
        (application as CaspianApplication).saveTorrentResumeDataIfStarted()
        super.onPause()
    }

    override fun onDestroy() {
        if (isFinishing) {
            val app = application as CaspianApplication
            app.pendingDownloadRequest?.cancel()
            app.pendingDownloadRequest = null
            app.isPickingDownloadDestination = false
        }
        if (::sessions.isInitialized) {
            if (isChangingConfigurations) {
                sessions.detachFromHost()
            } else if (isFinishing) {
                val app = application as CaspianApplication
                val privateDrained = !app.isDownloadCoordinatorInitialized() ||
                    app.downloadCoordinator.setPrivateContextActive(false)
                if (privateDrained) sessions.closeAll() else sessions.detachFromHost()
                workspace.clearPrivateTabs()
            }
        }
        permissionDialogs.values.forEach(AlertDialog::dismiss)
        permissionDialogs.clear()
        if (isFinishing) (application as CaspianApplication).privateContentProtection.clear()
        if (isFinishing && ::permissionStore.isInitialized) permissionStore.clearPrivateDecisions()
        if (::dataStore.isInitialized) dataStore.close()
        super.onDestroy()
    }

    private fun synchronizePrivateContext() {
        val hasPrivateTabs = workspace.allTabs().any(BrowserTab::isPrivate)
        val app = application as CaspianApplication
        val coordinator = if (app.isDownloadCoordinatorInitialized()) {
            app.downloadCoordinator
        } else null
        if (!hasPrivateTabs && coordinator != null &&
            !coordinator.setPrivateContextActive(false)
        ) return

        sessions.synchronizePrivateContext(
            hasPrivateTabs = hasPrivateTabs,
            activity = this
        )
        if (hasPrivateTabs) coordinator?.setPrivateContextActive(true)
        if (!hasPrivateTabs) app.privateContentProtection.clear()
    }

    private fun activateSelectedTab() {
        val wasSplitRendered = isSplitRendered
        isSplitRendered = false
        splitSessions.clear()
        splitPaneHomeViews.clear()
        splitPaneRecoveryViews.clear()
        splitPaneHeaders.clear()
        splitLoadingStates.clear()
        browserContent.removeAllViews()
        val tab = workspace.selectedTab()
        applyProfileCustomization()
        synchronizePrivateContext()
        if (wasSplitRendered) sessions.retainOnly(tab.id)
        activeSession = sessions.activate(tab, this, createListener(tab.id))
        applyContentProtectionPreferences()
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

    private fun renderSplitView() {
        val ids = workspace.splitTabIds() ?: return
        if (workspace.allTabs().any(BrowserTab::isPrivate)) {
            workspace.clearSplitTabs()
            activateSelectedTab()
            return
        }
        synchronizePrivateContext()
        val tabIds = ids.toList()
        val initialTabs = tabIds.map { id -> workspace.allTabs().first { it.id == id } }
        val sessionsById = sessions.activateSplit(
            initialTabs[0], initialTabs[1], this,
            createListener(initialTabs[0].id),
            createListener(initialTabs[1].id)
        )
        val tabs = tabIds.map { id -> workspace.allTabs().first { it.id == id } }
        splitSessions.clear()
        splitSessions.putAll(sessionsById)
        splitPaneHomeViews.clear()
        splitPaneRecoveryViews.clear()
        splitPaneHeaders.clear()
        splitLoadingStates.keys.retainAll(tabIds.toSet())
        tabIds.forEach { splitLoadingStates.putIfAbsent(it, false) }
        isSplitRendered = true
        browserContent.removeAllViews()

        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val root = LinearLayout(this).apply {
            orientation = if (landscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
            setBackgroundColor(Color.BLACK)
        }
        tabs.forEachIndexed { index, tab ->
            val profileId = tab.profileId ?: "default"
            val palette = preferences.appearancePalette(profileId)
            val accent = preferences.customAccentColor(profileId) ?: palette.accentColor
            val pane = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply {
                    cornerRadius = dp(14).toFloat()
                    setColor(palette.backgroundColor)
                    setStroke(dp(1), adjustColor(palette.surfaceColor, 1.3f))
                }
            }
            val header = TextView(this).apply {
                text = tab.title
                textSize = 12f
                maxLines = 1
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(13), 0, dp(13), 0)
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = dp(11).toFloat()
                    setColor(palette.surfaceColor)
                    setStroke(dp(1), if (tab.id == workspace.selectedTab().id) accent else adjustColor(palette.surfaceColor, 1.2f))
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { focusSplitTab(tab.id) }
            }
            splitPaneHeaders[tab.id] = header
            pane.addView(header, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(38)
            ).apply { setMargins(dp(5), dp(5), dp(5), dp(5)) })

            val content = FrameLayout(this).apply { setBackgroundColor(palette.backgroundColor) }
            val session = sessionsById.getValue(tab.id)
            content.addView(session.view, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            val home = TextView(this).apply {
                text = getString(R.string.home_title)
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(133, 130, 146))
            }
            content.addView(home, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            ))
            val recovery = TextView(this).apply {
                text = getString(R.string.renderer_crashed_message) + "\n\n" + getString(R.string.reload_page)
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(20), dp(20), dp(20))
                setTextColor(Color.rgb(133, 130, 146))
                isClickable = true
                setOnClickListener {
                    workspace.selectTab(tab.id)
                    recoverSelectedTab()
                }
            }
            content.addView(recovery, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            ))
            splitPaneHomeViews[tab.id] = home
            splitPaneRecoveryViews[tab.id] = recovery
            session.view.visibility = if (tab.url.isNullOrBlank() || tab.needsRecovery) View.GONE else View.VISIBLE
            home.visibility = if (tab.url.isNullOrBlank() && !tab.needsRecovery) View.VISIBLE else View.GONE
            recovery.visibility = if (tab.needsRecovery) View.VISIBLE else View.GONE
            pane.addView(content, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
            val paneParams = if (landscape) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            } else {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            }
            root.addView(pane, paneParams)
            if (index == 0) {
                val divider = View(this).apply { setBackgroundColor(adjustColor(palette.backgroundColor, 1.35f)) }
                root.addView(divider, if (landscape) {
                    LinearLayout.LayoutParams(dp(1), LinearLayout.LayoutParams.MATCH_PARENT)
                } else {
                    LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
                })
            }
            applyContentProtection(tab, session)
        }
        homeContent.visibility = View.GONE
        recoveryContent.visibility = View.GONE
        browserContent.addView(root, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        val focusedId = workspace.selectedTab().id.takeIf { it in ids.toList() } ?: ids.first
        focusSplitTab(focusedId)
        splitPaneHeaders[focusedId]?.let { BrowserMotion.enter(it) }
    }

    private fun focusSplitTab(tabId: String) {
        if (!isSplitRendered || splitSessions[tabId] == null) return
        workspace.selectTab(tabId)
        activeSession = splitSessions[tabId]
        val tab = workspace.selectedTab()
        applyProfileCustomization()
        applyContentProtection(tab, activeSession!!)
        addressInput.setText(tab.url.orEmpty())
        val recovering = tab.needsRecovery
        isLoading = splitLoadingStates[tabId] == true
        renderNavigationState(BrowserNavigationState(
            url = tab.url,
            canGoBack = !recovering && activeSession!!.canGoBack(),
            canGoForward = !recovering && activeSession!!.canGoForward(),
            isLoading = isLoading
        ))
        splitPaneHeaders.forEach { (id, header) ->
            val paneTab = workspace.allTabs().firstOrNull { it.id == id } ?: return@forEach
            val palette = preferences.appearancePalette(paneTab.profileId ?: "default")
            val accent = preferences.customAccentColor(paneTab.profileId ?: "default") ?: palette.accentColor
            header.background = GradientDrawable().apply {
                cornerRadius = dp(11).toFloat()
                setColor(palette.surfaceColor)
                setStroke(dp(if (id == tabId) 1.5f else 1), if (id == tabId) accent else adjustColor(palette.surfaceColor, 1.2f))
            }
        }
    }

    private fun startSplitView(tab: BrowserTab = workspace.selectedTab()) {
        if (tab.isPrivate || workspace.allTabs().any(BrowserTab::isPrivate)) {
            Toast.makeText(this, R.string.split_view_private_unavailable, Toast.LENGTH_SHORT).show()
            return
        }
        val otherTabs = workspace.allTabs().filter { !it.isPrivate && it.id != tab.id }
        if (otherTabs.isEmpty()) {
            Toast.makeText(this, R.string.split_view_requires_two_tabs, Toast.LENGTH_SHORT).show()
            return
        }
        if (isSplitRendered || workspace.splitTabIds() != null) exitSplitView()
        workspace.selectTab(tab.id)
        AlertDialog.Builder(this)
            .setTitle(R.string.choose_split_tab)
            .setItems(otherTabs.map { it.title }.toTypedArray()) { _, which ->
                val other = otherTabs[which]
                if (workspace.setSplitTabs(tab.id, other.id)) {
                    renderSplitView()
                    BrowserMotion.show(browserScreen, tabOverview, animateIncoming = false)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun exitSplitView() {
        if (!isSplitRendered && workspace.splitTabIds() == null) return
        workspace.clearSplitTabs()
        splitSessions.clear()
        splitPaneHomeViews.clear()
        splitPaneRecoveryViews.clear()
        splitPaneHeaders.clear()
        browserContent.removeAllViews()
        activeSession = null
        activateSelectedTab()
    }

    private fun showTabActions(tab: BrowserTab) {
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        val tabIndex = workspace.allTabs().indexOfFirst { it.id == tab.id }
        if (tabIndex > 0) {
            actions += getString(R.string.move_tab_earlier) to {
                if (workspace.moveTab(tab.id, -1)) renderTabs()
            }
        }
        if (tabIndex >= 0 && tabIndex < workspace.allTabs().lastIndex) {
            actions += getString(R.string.move_tab_later) to {
                if (workspace.moveTab(tab.id, 1)) renderTabs()
            }
        }
        if (!tab.isPrivate && workspace.allTabs().none(BrowserTab::isPrivate) &&
            workspace.allTabs().any { !it.isPrivate && it.id != tab.id }
        ) {
            actions += getString(R.string.split_view) to {
                if (isSplitRendered || workspace.splitTabIds() != null) exitSplitView()
                workspace.selectTab(tab.id)
                startSplitView(tab)
            }
        }
        if (workspace.allTabs().size > 1) {
            actions += getString(R.string.close_other_tabs) to { confirmCloseOtherTabs(tab) }
        }
        if (actions.isEmpty()) return
        AlertDialog.Builder(this)
            .setTitle(tab.title)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which -> actions[which].second() }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun confirmCloseOtherTabs(tab: BrowserTab) {
        AlertDialog.Builder(this)
            .setTitle(R.string.close_other_tabs)
            .setMessage(getString(R.string.close_other_tabs_confirmation, tab.title))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.close) { _, _ -> closeOtherTabs(tab) }
            .showWithMotion()
    }

    private fun closeOtherTabs(keepTab: BrowserTab) {
        val removeTabs = workspace.allTabs().filter { it.id != keepTab.id }
        dismissPermissionDialogsForTabs(removeTabs.mapTo(mutableSetOf()) { it.id })
        val pending = (application as CaspianApplication).pendingDownloadRequest
        if (pending != null && removeTabs.any { it.id == pending.tabId }) {
            pending.cancel()
            (application as CaspianApplication).pendingDownloadRequest = null
            (application as CaspianApplication).isPickingDownloadDestination = false
            pendingDownloadDialog?.dismiss()
        }
        removeTabs.forEach { tab ->
            sessions.closeTab(tab.id)
            workspace.closeTab(tab.id)
        }
        workspace.selectTab(keepTab.id)
        synchronizePrivateContext()
        if (workspace.allTabs().none(BrowserTab::isPrivate)) permissionStore.clearPrivateDecisions()
        activateSelectedTab()
        renderTabs()
        renderTabCount()
    }

    private fun createListener(tabId: String) = object : BrowserSessionListener {
        private fun currentTab(): BrowserTab? =
            workspace.allTabs().firstOrNull { it.id == tabId }

        private fun isFocused(): Boolean = workspace.selectedTab().id == tabId

        private fun updatePane(tab: BrowserTab) {
            val session = splitSessions[tabId] ?: return
            val recovering = tab.needsRecovery
            val hasPage = !tab.url.isNullOrBlank()
            session.view.visibility = if (recovering || !hasPage) View.GONE else View.VISIBLE
            splitPaneHomeViews[tabId]?.visibility =
                if (!recovering && !hasPage) View.VISIBLE else View.GONE
            splitPaneRecoveryViews[tabId]?.visibility =
                if (recovering) View.VISIBLE else View.GONE
        }

        override fun onDownloadRequested(request: BrowserDownloadRequest) {
            handleDownloadRequest(request)
        }

        override fun onRendererTerminated(status: String, errorCode: Int) {
            val tab = currentTab() ?: return
            workspace.setNeedsRecovery(tabId, true)
            updatePane(tab.copy(needsRecovery = true))
            splitLoadingStates[tabId] = false
            if (isFocused()) {
                isLoading = false
                if (!isSplitRendered) {
                    activeSession?.view?.visibility = View.GONE
                    recoveryContent.visibility = View.VISIBLE
                    homeContent.visibility = View.GONE
                }
                renderNavigationState(BrowserNavigationState(tab.url, false, false, false))
            }
        }

        override fun onPermissionRequest(request: BrowserPermissionRequest) {
            val tab = currentTab()
            if (tab == null) request.deny() else handleWebsitePermissionRequest(request, tab)
        }

        override fun onPermissionRequestCanceled(requestId: String) {
            permissionDialogs.remove(requestId)?.dismiss()
            if (pendingOsPermission?.request?.id == requestId) pendingOsPermission?.canceled = true
        }

        override fun onNavigationStateChanged(state: BrowserNavigationState) {
            val tab = currentTab() ?: return
            workspace.updateTab(tabId, state.url, tab.title)
            val updated = tab.copy(url = state.url)
            updatePane(updated)
            if (isFocused()) {
                renderNavigationState(state)
                if (addressInput.text.toString() != state.url.orEmpty()) addressInput.setText(state.url.orEmpty())
                if (!isSplitRendered) {
                    activeSession?.view?.visibility = if (state.url.isNullOrBlank()) View.GONE else View.VISIBLE
                    homeContent.visibility = if (state.url.isNullOrBlank()) View.VISIBLE else View.GONE
                }
            }
        }

        override fun onPageTitleChanged(title: String?) {
            val tab = currentTab() ?: return
            val updatedTitle = title?.takeIf(String::isNotBlank) ?: tab.title
            workspace.updateTab(tabId, tab.url, updatedTitle)
            splitPaneHeaders[tabId]?.text = updatedTitle
        }

        override fun onLoadProgressChanged(progress: Int) {
            if (isFocused()) pageProgress.progress = progress.coerceIn(0, 100)
        }

        override fun onLoadStarted(url: String?) {
            val tab = currentTab() ?: return
            updatePane(tab.copy(url = url ?: tab.url))
            splitLoadingStates[tabId] = true
            if (isFocused()) {
                isLoading = true
                renderLoadingState()
                if (!isSplitRendered) {
                    activeSession?.view?.visibility = View.VISIBLE
                    homeContent.visibility = View.GONE
                }
            }
        }

        override fun onLoadFinished(url: String?) {
            val tab = currentTab() ?: return
            val finalUrl = url ?: tab.url
            workspace.updateTab(tabId, finalUrl, tab.title)
            updatePane(tab.copy(url = finalUrl))
            splitLoadingStates[tabId] = false
            if (isFocused()) {
                isLoading = false
                pageProgress.progress = 100
                renderLoadingState()
            }
            if (!tab.isPrivate && !finalUrl.isNullOrBlank()) {
                dataStore.addVisit(tab.profileId ?: "default", finalUrl, tab.title)
            }
        }

        override fun onLoadFailed(url: String?, errorCode: Int, description: String?) {
            splitLoadingStates[tabId] = false
            if (isFocused()) {
                isLoading = false
                renderLoadingState()
            }
        }
    }

    private fun navigate(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return
        if (value.startsWith("magnet:?", ignoreCase = true)) {
            addTorrentMagnet(value)
            return
        }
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
            preferences.searchEngine(workspace.selectedTab().profileId ?: "default").buildSearchUrl(value)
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
            val site = runCatching { Uri.parse(tab.url.orEmpty()).host?.lowercase() }.getOrNull()
            if (!site.isNullOrBlank()) {
                if (tab.isPrivate) {
                    val app = application as CaspianApplication
                    val exceptions = app.privateContentProtection.sites()
                    val isException = site in exceptions
                    menu.add(if (isException) R.string.enable_protection_for_site else R.string.disable_protection_for_site)
                        .setOnMenuItemClickListener {
                            val updated = app.privateContentProtection.toggle(site)
                            activeSession?.setContentProtectionExceptions(updated)
                            Toast.makeText(
                                this@MainActivity,
                                if (isException) R.string.private_protection_enabled_for_site else R.string.private_protection_disabled_for_site,
                                Toast.LENGTH_SHORT
                            ).show()
                            true
                        }
                } else {
                    val profileId = tab.profileId ?: "default"
                    val exceptions = preferences.adBlockExceptions(profileId)
                    val isException = site in exceptions
                    menu.add(if (isException) R.string.enable_protection_for_site else R.string.disable_protection_for_site)
                        .setOnMenuItemClickListener {
                            val updated = exceptions.toMutableSet().apply { if (isException) remove(site) else add(site) }
                            preferences.setAdBlockExceptions(updated, profileId)
                            activeSession?.setContentProtectionExceptions(updated)
                            Toast.makeText(this@MainActivity, if (isException) R.string.protection_enabled_for_site else R.string.protection_disabled_for_site, Toast.LENGTH_SHORT).show()
                            true
                        }
                }
            }
            if (!tab.isPrivate) {
                menu.add(R.string.bookmarks).setOnMenuItemClickListener {
                    showSavedPages(dataStore.bookmarks(tab.profileId ?: "default"), R.string.bookmarks)
                    true
                }
                menu.add(R.string.history).setOnMenuItemClickListener {
                    showSavedPages(dataStore.history(tab.profileId ?: "default"), R.string.history)
                    true
                }
            }
            menu.add(R.string.downloads).setOnMenuItemClickListener {
                showDownloads()
                true
            }
            menu.add(if (workspace.splitTabIds() != null) R.string.exit_split_view else R.string.split_view)
                .apply {
                    isEnabled = workspace.splitTabIds() != null ||
                        (!tab.isPrivate && workspace.allTabs().none(BrowserTab::isPrivate) &&
                            workspace.allTabs().any { !it.isPrivate && it.id != tab.id })
                    setOnMenuItemClickListener {
                        if (workspace.splitTabIds() != null) exitSplitView() else startSplitView(tab)
                        true
                    }
                }
            if (!tab.isPrivate) {
                menu.add(R.string.torrent_add_file).setOnMenuItemClickListener {
                    chooseTorrentFile.launch(arrayOf("application/x-bittorrent", "application/octet-stream"))
                    true
                }
            }
            if (!tab.isPrivate) {
                menu.add(R.string.clear_history).setOnMenuItemClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle(R.string.clear_history)
                        .setMessage(R.string.clear_history_confirmation)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.clear) { _, _ ->
                            dataStore.clearHistory(tab.profileId ?: "default")
                        }
                        .showWithMotion()
                    true
                }
            }
            if (workspace.allTabs().any(BrowserTab::isPrivate)) {
                menu.add(R.string.clear_private_session).setOnMenuItemClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle(R.string.clear_private_session)
                        .setMessage(R.string.clear_private_session_confirmation)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.clear) { _, _ ->
                            clearPrivateSession()
                        }
                        .showWithMotion()
                    true
                }
            }
            menu.add(R.string.settings_title).setOnMenuItemClickListener {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                true
            }
            menu.add(R.string.location_access).setOnMenuItemClickListener {
                showLocationAccessSetup()
                true
            }
            show()
        }
    }


    private fun clearPrivateSession() {
        val app = application as CaspianApplication
        val privateTabIds = workspace.allTabs()
            .filter(BrowserTab::isPrivate)
            .map(BrowserTab::id)

        privateTabIds.forEach(sessions::closeTab)
        workspace.clearPrivateTabs()

        app.pendingDownloadRequest?.takeIf { it.isPrivate }?.let { request ->
            request.cancel()
            app.pendingDownloadRequest = null
            app.isPickingDownloadDestination = false
            pendingDownloadDialog?.dismiss()
            pendingDownloadDialog = null
        }

        permissionDialogTabIds.filterValues { it in privateTabIds }.keys.toList().forEach { requestId ->
            permissionDialogs.remove(requestId)?.dismiss()
            permissionDialogTabIds.remove(requestId)
        }
        permissionStore.clearPrivateDecisions()
        app.privateContentProtection.clear()
        synchronizePrivateContext()
        activateSelectedTab()
        showBrowser()
    }

    private fun applyContentProtectionPreferences() {
        if (isSplitRendered) {
            splitSessions.forEach { (tabId, session) ->
                val tab = workspace.allTabs().firstOrNull { it.id == tabId } ?: return@forEach
                applyContentProtection(tab, session)
            }
        } else {
            val tab = workspace.selectedTab()
            activeSession?.let { applyContentProtection(tab, it) }
        }
    }

    private fun applyContentProtection(tab: BrowserTab, session: BrowserSession) {
        if (tab.isPrivate) {
            session.setContentProtectionEnabled(true)
            session.setContentProtectionExceptions((application as CaspianApplication).privateContentProtection.sites())
        } else {
            val profileId = tab.profileId ?: "default"
            session.setContentProtectionEnabled(preferences.adBlockingEnabled(profileId))
            session.setContentProtectionExceptions(preferences.adBlockExceptions(profileId))
        }
    }

    private fun handleDownloadRequest(request: BrowserDownloadRequest) {
        val app = application as CaspianApplication
        if (app.pendingDownloadRequest != null) {
            request.cancel()
            Toast.makeText(this, R.string.download_destination_busy, Toast.LENGTH_SHORT).show()
            return
        }
        app.pendingDownloadRequest = request
        showDownloadDestinationDialog(request)
    }

    private fun showDownloadDestinationDialog(request: BrowserDownloadRequest) {
        val app = application as CaspianApplication
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.download_title)
            .setMessage(request.suggestedName)
            .setItems(
                arrayOf(
                    getString(R.string.download_to_caspian_downloads),
                    getString(R.string.download_choose_location)
                )
            ) { _, choice ->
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
            .create()
        dialog.setOnCancelListener {
            if (app.pendingDownloadRequest === request) {
                app.pendingDownloadRequest = null
                request.cancel()
            }
        }
        dialog.setOnDismissListener {
            if (pendingDownloadDialog === dialog) pendingDownloadDialog = null
        }
        pendingDownloadDialog = dialog
        BrowserMotion.showDialog(dialog)
    }

    private fun beginDownload(request: BrowserDownloadRequest, destination: Uri?) {
        if (destination != null && !request.isPrivate) {
            val permissionRetained = runCatching {
                contentResolver.takePersistableUriPermission(
                    destination,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }.isSuccess
            if (!permissionRetained) {
                request.cancel()
                Toast.makeText(this, R.string.download_save_failed, Toast.LENGTH_SHORT).show()
                return
            }
        }
        Toast.makeText(
            this,
            if (downloadCoordinator.beginDownload(request, destination)) {
                R.string.download_started
            } else {
                R.string.download_save_failed
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showDownloads() {
        downloadCoordinator.refresh {
            showDownloadList()
        }
    }

    private fun handleIncomingTorrentIntent(incoming: Intent?) {
        if (incoming == null) return
        when (incoming.action) {
            Intent.ACTION_VIEW -> {
                val uri = incoming.data ?: return
                if (uri.scheme.equals("magnet", ignoreCase = true)) {
                    addTorrentMagnet(uri.toString())
                } else if (incoming.type == "application/x-bittorrent" ||
                    uri.toString().endsWith(".torrent", ignoreCase = true)
                ) {
                    importTorrentFile(uri)
                }
            }
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                val uri = incoming.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri ?: return
                importTorrentFile(uri)
            }
        }
    }

    private fun rejectPrivateTorrentAction(): Boolean {
        if (!::workspace.isInitialized || !workspace.selectedTab().isPrivate) return false
        Toast.makeText(this, R.string.private_torrent_unavailable, Toast.LENGTH_SHORT).show()
        return true
    }

    private fun addTorrentMagnet(uri: String) {
        if (rejectPrivateTorrentAction()) return
        (application as CaspianApplication).torrentEngine.addMagnet(uri) { record ->
            runOnUiThread {
                if (record == null || record.state == "ERROR") {
                    Toast.makeText(this, R.string.torrent_import_failed, Toast.LENGTH_SHORT).show()
                    if (record != null && !isFinishing &&
                        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                    ) showDownloads()
                } else {
                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                        TorrentTransferScheduler.schedule(this)
                    }
                    Toast.makeText(this, R.string.torrent_added, Toast.LENGTH_SHORT).show()
                    if (!isFinishing && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) showDownloads()
                }
            }
        }
    }

    private fun importTorrentFile(uri: Uri) {
        if (rejectPrivateTorrentAction()) return
        (application as CaspianApplication).torrentEngine.importTorrentFile(uri, null) { record ->
            runOnUiThread {
                if (record == null || record.state == "ERROR") {
                    Toast.makeText(this, R.string.torrent_import_failed, Toast.LENGTH_SHORT).show()
                    if (record != null && !isFinishing &&
                        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                    ) showDownloads()
                } else {
                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                        TorrentTransferScheduler.schedule(this)
                    }
                    Toast.makeText(this, R.string.torrent_added, Toast.LENGTH_SHORT).show()
                    if (!isFinishing && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) showDownloads()
                }
            }
        }
    }

    private fun showDownloadList() {
        val records = downloadCoordinator.records()
        val app = application as CaspianApplication
        val torrents = app.torrentStore.records()
        if (records.isEmpty() && torrents.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(R.string.downloads)
                .setMessage(R.string.downloads_empty)
                .setPositiveButton(android.R.string.ok, null)
                .showWithMotion()
            return
        }
        val entries = records.map { record ->
            val name = downloadCoordinator.displayName(record)
            val progress = if (record.totalBytes > 0) {
                " · ${(record.receivedBytes * 100 / record.totalBytes).coerceIn(0, 100)}%"
            } else ""
            "$name\n${record.state.lowercase().replace('_', ' ')}$progress"
        } + torrents.map { record ->
            val snapshot = app.torrentSnapshot(record.id)
            val snapshotTotal = snapshot?.totalBytes ?: 0L
            val totalBytes = snapshotTotal.takeIf { it > 0L } ?: record.totalBytes
            val downloadedBytes = if (snapshotTotal > 0L) {
                snapshot?.downloadedBytes ?: record.downloadedBytes
            } else record.downloadedBytes
            val percent = if (totalBytes > 0L) {
                " · ${(downloadedBytes * 100 / totalBytes).coerceIn(0, 100)}%"
            } else if (record.state in setOf("COMPLETED", "SEEDING", "FINISHED")) {
                " · 100%"
            } else ""
            val publication = when {
                record.publishedAtMillis > 0L -> " · saved"
                record.state in setOf("COMPLETED", "SEEDING", "FINISHED") -> " · not saved"
                else -> ""
            }
            "${record.name}\nTorrent · ${record.state.lowercase().replace('_', ' ')}$percent$publication"
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.downloads)
            .setItems(entries.toTypedArray()) { _, index ->
                if (index < records.size) {
                    showDownloadActions(records[index])
                } else {
                    showTorrentActions(torrents[index - records.size])
                }
            }
            .setPositiveButton(android.R.string.ok, null)
            .showWithMotion()
    }

    private fun showTorrentActions(record: com.revivelabs.caspianbrowser.downloads.TorrentRecord) {
        val app = application as CaspianApplication
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        if (record.state in setOf("ADDING", "QUEUED", "DOWNLOADING", "SEEDING", "FINISHED")) {
            actions += getString(R.string.torrent_pause) to { app.torrentEngine.pause(record.id) }
        }
        if (record.state == "PAUSED") {
            actions += getString(R.string.torrent_resume) to {
                app.torrentEngine.resume(record.id)
                TorrentTransferScheduler.schedule(this)
            }
        }
        if (record.publishedAtMillis == 0L && (
                record.state in setOf("COMPLETED", "SEEDING", "FINISHED") ||
                    (record.totalBytes > 0L && record.downloadedBytes >= record.totalBytes)
            )
        ) {
            actions += getString(R.string.torrent_publish) to { app.torrentEngine.publishNow(record.id) }
        }
        actions += getString(R.string.torrent_choose_folder) to {
            app.pendingTorrentDestinationId = record.id
            chooseTorrentDestination.launch(null)
        }
        actions += getString(R.string.torrent_remove) to {
            AlertDialog.Builder(this)
                .setTitle(R.string.torrent_remove)
                .setMessage(R.string.torrent_remove_confirmation)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.remove) { _, _ ->
                    app.torrentEngine.remove(record.id, deletePayload = true)
                    Toast.makeText(this, R.string.remove, Toast.LENGTH_SHORT).show()
                }
                .showWithMotion()
        }
        AlertDialog.Builder(this)
            .setTitle(record.name)
            .setItems(actions.map { it.first }.toTypedArray()) { _, index ->
                actions[index].second.invoke()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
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
        val name = downloadCoordinator.displayName(record)
        AlertDialog.Builder(this)
            .setTitle(name)
            .setItems(actions.map { it.first }.toTypedArray()) { _, index ->
                downloadCoordinator.controlDownload(
                    record,
                    actions[index].second
                ) { changed ->
                    if (changed) {
                        if (actions[index].second == BrowserDownloadAction.REMOVE) {
                            downloadCoordinator.forgetRecord(record)
                        }
                        downloadCoordinator.refresh()
                    } else {
                        Toast.makeText(this, R.string.download_action_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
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
                .showWithMotion()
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
            .showWithMotion()
    }

    private fun showSavedPages(pages: List<SavedPage>, title: Int) {
        if (pages.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(if (title == R.string.history) R.string.history_empty else R.string.bookmarks_empty)
                .setPositiveButton(android.R.string.ok, null)
                .showWithMotion()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(pages.map { "${it.title}\n${it.url}" }.toTypedArray()) { _, index ->
                navigateToUrl(pages[index].url)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .showWithMotion()
    }

    private fun navigateToUrl(url: String) {
        val tab = workspace.selectedTab()
        workspace.updateTab(tab.id, url, tab.title)
        addressInput.setText(url)
        if (isSplitRendered) {
            splitLoadingStates[tab.id] = true
            splitPaneHomeViews[tab.id]?.visibility = View.GONE
            splitPaneRecoveryViews[tab.id]?.visibility = View.GONE
        } else {
            recoveryContent.visibility = View.GONE
            homeContent.visibility = View.GONE
        }
        if (tab.needsRecovery) {
            workspace.setNeedsRecovery(tab.id, false)
            sessions.closeTab(tab.id)
            activeSession = null
            if (isSplitRendered) renderSplitView() else activateSelectedTab()
            return
        }
        activeSession?.view?.visibility = View.VISIBLE
        isLoading = true
        pageProgress.progress = 0
        renderLoadingState()
        activeSession?.loadUrl(url)
    }

    private fun showHome() {
        val tab = workspace.selectedTab()
        workspace.updateTab(tab.id, null, "New tab")
        addressInput.setText("")
        isLoading = false
        renderLoadingState()
        if (isSplitRendered) {
            workspace.setNeedsRecovery(tab.id, false)
            if (tab.needsRecovery) {
                sessions.closeTab(tab.id)
                activeSession = null
                renderSplitView()
                return
            }
            activeSession?.view?.visibility = View.GONE
            splitPaneHomeViews[tab.id]?.visibility = View.VISIBLE
            splitPaneRecoveryViews[tab.id]?.visibility = View.GONE
            splitPaneHeaders[tab.id]?.text = getString(R.string.start_page_label)
            splitLoadingStates[tab.id] = false
            return
        }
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
        if (isSplitRendered) {
            renderSplitView()
        } else {
            recoveryContent.visibility = View.GONE
            activateSelectedTab()
        }
    }

    private fun showTabs() {
        renderTabs()
        BrowserMotion.show(tabOverview, browserScreen)
    }

    private fun showBrowser() {
        BrowserMotion.show(browserScreen, tabOverview, animateIncoming = false)
        if (workspace.splitTabIds() != null) {
            if (!isSplitRendered) renderSplitView() else focusSplitTab(workspace.selectedTab().id)
        } else {
            activateSelectedTab()
        }
        renderTabCount()
    }

    private fun dismissPermissionDialogsForTabs(tabIds: Set<String>) {
        permissionDialogTabIds.filterValues { it in tabIds }.keys.toList().forEach { requestId ->
            permissionDialogs.remove(requestId)?.dismiss()
            permissionDialogTabIds.remove(requestId)
            if (pendingOsPermission?.request?.id == requestId) pendingOsPermission?.canceled = true
        }
    }

    private fun closeTab(tab: BrowserTab) {
        dismissPermissionDialogsForTabs(setOf(tab.id))
        val app = application as CaspianApplication
        if (app.pendingDownloadRequest?.tabId == tab.id) {
            app.pendingDownloadRequest?.cancel()
            app.pendingDownloadRequest = null
            app.isPickingDownloadDestination = false
            pendingDownloadDialog?.dismiss()
        }
        sessions.closeTab(tab.id)
        workspace.closeTab(tab.id)
        synchronizePrivateContext()
        if (workspace.allTabs().none(BrowserTab::isPrivate)) permissionStore.clearPrivateDecisions()
        if (workspace.splitTabIds() != null) {
            focusSplitTab(workspace.selectedTab().id)
        } else if (isSplitRendered || workspace.selectedTab().id != sessions.activeTabId()) {
            activateSelectedTab()
        }
        renderTabs()
        renderTabCount()
    }

    private fun renderTabs() {
        val tabs = workspace.allTabs()
        val splitIds = workspace.splitTabIds()?.toList().orEmpty()
        tabGrid.removeAllViews()
        tabGrid.columnCount = 2
        findViewById<TextView>(R.id.tab_overview_count).text = tabs.size.toString()

        tabs.forEach { tab ->
            val card = createTabCard(
                tab,
                tab.id == workspace.selectedTab().id,
                tab.id in splitIds
            )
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

    private fun createTabCard(tab: BrowserTab, isSelected: Boolean, isSplitMember: Boolean): View {
        val tabProfileId = tab.profileId ?: "default"
        val tabPalette = preferences.appearancePalette(tabProfileId)
        val tabAccent = preferences.customAccentColor(tabProfileId) ?: tabPalette.accentColor
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(13), dp(12), dp(11), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(tabPalette.surfaceColor)
                setStroke(dp(if (isSelected) 1.5f else 1f).toInt(),
                    if (isSelected) tabAccent else adjustColor(tabPalette.surfaceColor, 1.35f))
            }
            isClickable = true
            isFocusable = true
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val type = TextView(this).apply {
            text = when {
                tab.isPrivate -> getString(R.string.private_tab_label)
                isSplitMember -> getString(R.string.split_view)
                else -> getString(R.string.tabs_title)
            }
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(if (tab.isPrivate) Color.rgb(177, 138, 232) else tabAccent)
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
            setTextColor(Color.WHITE)
            setPadding(0, dp(9), 0, 0)
        }
        card.addView(title)

        val address = TextView(this).apply {
            text = tab.url ?: getString(R.string.start_page_label)
            textSize = 11f
            maxLines = 2
            setTextColor(adjustColor(tabPalette.surfaceColor, 2.5f))
            setPadding(0, dp(5), 0, 0)
        }
        card.addView(address)

        card.setOnClickListener {
            workspace.selectTab(tab.id)
            showBrowser()
        }
        card.setOnLongClickListener {
            showTabActions(tab)
            true
        }
        close.setOnClickListener { closeTab(tab) }
        if (isSelected) BrowserMotion.enter(card)
        return card
    }


    private fun applyProfileCustomization() {
        val profileId = workspace.selectedTab().profileId ?: "default"
        val palette = preferences.appearancePalette(profileId)
        val accent = preferences.customAccentColor(profileId) ?: palette.accentColor
        browserScreen.setBackgroundColor(palette.backgroundColor)
        browserContent.setBackgroundColor(palette.backgroundColor)
        tabOverview.setBackgroundColor(palette.backgroundColor)
        findViewById<View>(R.id.address_bar).background = GradientDrawable().apply {
            cornerRadius = dp(17).toFloat()
            setColor(palette.surfaceColor)
            setStroke(dp(1), adjustColor(palette.surfaceColor, 1.16f))
        }
        bottomToolbar.setBackgroundColor(palette.backgroundColor)
        findViewById<View>(R.id.toolbar_divider).setBackgroundColor(adjustColor(palette.backgroundColor, 1.22f))
        findViewById<TextView>(R.id.tab_overview_title).setTextColor(Color.WHITE)
        findViewById<TextView>(R.id.tab_overview_count).setTextColor(adjustColor(palette.backgroundColor, 2.4f))
        styleOverviewAction(R.id.new_tab_button, palette.surfaceColor, Color.WHITE)
        styleOverviewAction(R.id.new_private_tab_button, palette.surfaceColor, accent)
        homeButton.visibility = if (preferences.showHomeButton(profileId)) View.VISIBLE else View.GONE
        bottomToolbar.layoutParams = bottomToolbar.layoutParams.apply {
            height = dp(if (preferences.compactToolbar(profileId)) 54 else 62)
        }
        findViewById<ImageView>(R.id.search_icon).setColorFilter(accent)
        reloadButton.setColorFilter(accent)
        backButton.setColorFilter(accent)
        forwardButton.setColorFilter(accent)
        homeButton.setColorFilter(accent)
        findViewById<ImageView>(R.id.privacy_button).setColorFilter(accent)
        findViewById<ImageView>(R.id.profile_button).setColorFilter(accent)
        findViewById<ImageView>(R.id.tabs_icon).setColorFilter(accent)
        findViewById<ImageView>(R.id.menu_button).setColorFilter(accent)
        pageProgress.progressTintList = android.content.res.ColorStateList.valueOf(accent)
    }

    private fun adjustColor(color: Int, factor: Float): Int = Color.rgb(
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )

    private fun styleOverviewAction(id: Int, surface: Int, foreground: Int) {
        findViewById<TextView>(id).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(15).toFloat()
                setColor(surface)
            }
            setTextColor(foreground)
        }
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
        } else if (isSplitRendered) {
            exitSplitView()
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
        permissionDialogTabIds[request.id] = tab.id
        dialog.setOnDismissListener {
            permissionDialogs.remove(request.id)
            permissionDialogTabIds.remove(request.id)
        }
        BrowserMotion.showDialog(dialog)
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
