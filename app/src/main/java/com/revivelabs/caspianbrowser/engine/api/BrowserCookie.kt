package com.revivelabs.caspianbrowser.engine.api

/** Cookie metadata exposed to browser settings; the secret value is deliberately omitted. */
data class BrowserCookie(
    val name: String,
    val domain: String,
    val path: String,
    val expiresAtMillis: Long,
    val isSecure: Boolean,
    val isHttpOnly: Boolean,
    val sameSite: String
)
