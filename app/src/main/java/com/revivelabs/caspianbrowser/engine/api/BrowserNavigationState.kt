package com.revivelabs.caspianbrowser.engine.api

data class BrowserNavigationState(
    val url: String?,
    val canGoBack: Boolean,
    val canGoForward: Boolean,
    val isLoading: Boolean
)
