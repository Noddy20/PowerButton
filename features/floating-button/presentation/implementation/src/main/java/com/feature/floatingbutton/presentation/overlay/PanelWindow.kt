package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.actions.domain.model.Action
import com.feature.floatingbutton.presentation.panel.FloatingPanelOverlay

/** The expanded panel over a full-screen scrim, in its own window while the bubble is hidden. */
internal class PanelWindow(private val service: AccessibilityService, private val windowManager: WindowManager) {
    private var view: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null

    val isShown: Boolean get() = view != null

    fun show(
        actions: List<Action>,
        onRight: Boolean,
        anchorCenterY: Int,
        onAction: (Action) -> Unit,
        onClose: () -> Unit
    ) {
        if (view != null) return
        val owner = OverlayLifecycleOwner().also { lifecycleOwner = it }
        val composeView = ComposeView(service).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                PowerButtonTheme {
                    FloatingPanelOverlay(
                        actions = actions,
                        onRight = onRight,
                        anchorCenterY = anchorCenterY,
                        onAction = onAction,
                        onClose = onClose
                    )
                }
            }
        }
        owner.onShow()
        windowManager.addView(composeView, layoutParams())
        view = composeView
    }

    fun hide() {
        view?.let(windowManager::removeView)
        view = null
        lifecycleOwner?.onHide()
        lifecycleOwner = null
    }

    /** The panel's view, for haptics, while it's shown. */
    val shownView: ComposeView? get() = view

    private fun layoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        // Full screen, so a tap anywhere outside the panel lands on the scrim and closes it.
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    )
}
