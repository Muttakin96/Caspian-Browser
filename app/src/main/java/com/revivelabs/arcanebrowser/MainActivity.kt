package com.revivelabs.arcanebrowser

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.revivelabs.arcanebrowser.tabs.BrowserTab
import com.revivelabs.arcanebrowser.tabs.TabWorkspace

class MainActivity : AppCompatActivity() {
    private lateinit var workspace: TabWorkspace
    private lateinit var browserScreen: View
    private lateinit var tabOverview: View
    private lateinit var tabGrid: GridLayout
    private lateinit var tabCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        workspace = (application as ArcaneApplication).tabWorkspace
        browserScreen = findViewById(R.id.browser_screen)
        tabOverview = findViewById(R.id.tab_overview)
        tabGrid = findViewById(R.id.tab_grid)
        tabCount = findViewById(R.id.tab_count)

        findViewById<View>(R.id.tabs_button).setOnClickListener { showTabs() }
        findViewById<View>(R.id.new_tab_button).setOnClickListener {
            workspace.createTab(isPrivate = false)
            showBrowser()
        }
        findViewById<View>(R.id.new_private_tab_button).setOnClickListener {
            workspace.createTab(isPrivate = true)
            showBrowser()
        }
        renderTabCount()
    }

    private fun showTabs() {
        renderTabs()
        browserScreen.visibility = View.GONE
        tabOverview.visibility = View.VISIBLE
    }

    private fun showBrowser() {
        tabOverview.visibility = View.GONE
        browserScreen.visibility = View.VISIBLE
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
        close.setOnClickListener {
            workspace.closeTab(tab.id)
            renderTabs()
            renderTabCount()
        }
        return card
    }

    private fun renderTabCount() {
        tabCount.text = workspace.allTabs().size.toString()
    }

    override fun onBackPressed() {
        if (tabOverview.visibility == View.VISIBLE) {
            showBrowser()
        } else {
            super.onBackPressed()
        }
    }

    private fun dp(value: Number): Int =
        (value.toFloat() * resources.displayMetrics.density).toInt()
}
