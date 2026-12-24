package com.revivelabs.arcanebrowser.engine.api

data class BrowserSessionConfiguration(
    val profileId: String?,
    val isPrivate: Boolean = false
)
