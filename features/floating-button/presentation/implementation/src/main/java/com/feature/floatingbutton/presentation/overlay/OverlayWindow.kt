package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService

/** The floating button's window over other apps. */
internal interface OverlayWindow {
    fun show()

    fun hide()
}

/** Makes the overlay window for a connected service, whose WindowManager can add accessibility overlays. */
internal fun interface OverlayWindowFactory {
    fun create(service: AccessibilityService): OverlayWindow
}
