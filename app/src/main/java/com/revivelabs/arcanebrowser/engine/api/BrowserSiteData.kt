package com.revivelabs.caspianbrowser.engine.api

/** Storage and cookie totals reported for one site by the active browser engine. */
data class BrowserSiteData(
    val site: String,
    val storageBytes: Long,
    val cookieCount: Long
)
