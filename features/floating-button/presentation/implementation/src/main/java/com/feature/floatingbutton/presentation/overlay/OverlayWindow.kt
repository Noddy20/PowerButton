package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.feature.floatingbutton.data.bubble.BubblePosition

/** The floating button's window over other apps. */
internal interface OverlayWindow {
    /**
     * Shows the bubble at [saved], or at its starting place when it was never moved, with the
     * one-time hint beside it when [showHint].
     */
    fun show(saved: BubblePosition?, showHint: Boolean)

    fun hide()
}

/**
 * Makes the overlay window for a connected service, whose WindowManager can add accessibility
 * overlays. The window calls [onMoved] with the snapped position after each drag.
 */
internal fun interface OverlayWindowFactory {
    fun create(service: AccessibilityService, onMoved: (BubblePosition) -> Unit): OverlayWindow
}
