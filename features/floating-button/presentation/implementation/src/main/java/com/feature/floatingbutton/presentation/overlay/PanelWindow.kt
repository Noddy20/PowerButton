package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.WindowManager
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.core.designsystem.compose.PowerButtonTheme
import com.core.logger.Logger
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
        anchorScreenY: Int,
        onAction: (Action) -> Unit,
        onClose: () -> Unit
    ) {
        if (view != null) return
        val owner = OverlayLifecycleOwner().also { lifecycleOwner = it }
        // Converted to the window's own coordinates once it's laid out.
        val anchorCenterY = mutableIntStateOf(anchorScreenY)
        val composeView = ComposeView(service).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                PowerButtonTheme {
                    FloatingPanelOverlay(
                        actions = actions,
                        onRight = onRight,
                        anchorCenterY = anchorCenterY.intValue,
                        onAction = onAction,
                        onClose = onClose
                    )
                }
            }
        }
        owner.onShow()
        try {
            windowManager.addView(composeView, layoutParams())
        } catch (e: WindowManager.BadTokenException) {
            Logger.w("Floating panel not shown", e)
            owner.onHide()
            lifecycleOwner = null
            onClose()
            return
        }
        view = composeView
        composeView.post {
            val location = IntArray(2).also(composeView::getLocationOnScreen)
            anchorCenterY.intValue = anchorScreenY - location[1]
        }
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
