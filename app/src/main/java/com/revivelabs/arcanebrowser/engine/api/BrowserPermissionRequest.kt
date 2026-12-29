package com.revivelabs.caspianbrowser.engine.api

enum class BrowserPermissionType {
    CAMERA,
    CLIPBOARD_READ,
    GEOLOCATION,
    MICROPHONE,
    NFC,
    NOTIFICATIONS,
    OTHER
}

enum class BrowserPermissionDecision {
    ALLOW,
    BLOCK
}

/**
 * Engine-neutral representation of a website permission request.
 * The engine adapter owns the underlying request and its one-shot response.
 */
class BrowserPermissionRequest(
    val id: String,
    val origin: String,
    val permissions: Set<BrowserPermissionType>,
    private val grantAction: () -> Unit,
    private val denyAction: () -> Unit
) {
    fun grant() = grantAction()
    fun deny() = denyAction()
}
