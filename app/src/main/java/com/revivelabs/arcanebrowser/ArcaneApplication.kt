package com.revivelabs.arcanebrowser

import android.app.Application
import com.revivelabs.arcanebrowser.tabs.TabWorkspace

class ArcaneApplication : Application() {
    val tabWorkspace: TabWorkspace by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TabWorkspace(this)
    }
}
