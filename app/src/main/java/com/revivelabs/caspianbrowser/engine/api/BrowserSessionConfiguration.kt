package com.revivelabs.caspianbrowser.engine.api

data class BrowserSessionConfiguration(
    val profileId: String?,
    val isPrivate: Boolean = false
)
