package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.feature.actions.domain.model.Action
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.data.bubble.BubbleSize

/** The floating button's window over other apps. */
internal interface OverlayWindow {
    /**
     * Shows the bubble at [saved], or at its starting place when it was never moved, with the
     * one-time hint beside it when [showHint]. Returns true when the hint was actually shown.
     */
    fun show(saved: BubblePosition?, showHint: Boolean): Boolean

    fun hide()

    /** Resizes the bubble, keeping it on its edge. */
    fun setBubbleSize(size: BubbleSize)

    /** Brings the bubble back after an action from the panel, which leaves it hidden. */
    fun showBubble()
}

/** What the window reports back to the overlay, which owns storage and the actions. */
internal interface OverlayCallbacks {
    /** The actions the panel shows, as picked in Settings. */
    val shownActions: List<Action>

    /** The bubble was dragged and snapped to [position]. */
    fun onMoved(position: BubblePosition)

    /** An action in the panel was tapped; the panel has closed and the bubble is still hidden. */
    fun onAction(action: Action)

    /** The bubble was long-pressed: hide it until the app is next opened. */
    fun onLongPress()

    /** Runs [haptic], the window's own haptic call, if the haptic feedback setting is on. */
    fun onTapHaptic(haptic: () -> Unit)
}

/** Makes the overlay window for a connected service, whose WindowManager can add accessibility overlays. */
internal fun interface OverlayWindowFactory {
    fun create(service: AccessibilityService, callbacks: OverlayCallbacks): OverlayWindow
}
