package com.revivelabs.caspianbrowser.tabs

data class BrowserTab(
    val id: String,
    val profileId: String?,
    val isPrivate: Boolean,
    val url: String?,
    val title: String,
    val needsRecovery: Boolean = false
)
