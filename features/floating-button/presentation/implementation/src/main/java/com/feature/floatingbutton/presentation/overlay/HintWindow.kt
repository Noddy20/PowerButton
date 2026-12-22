package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.presentation.bubble.BubbleHintChip
import com.feature.floatingbutton.presentation.bubble.BubblePlacement
import com.feature.floatingbutton.presentation.bubble.ScreenSize

/**
 * The one-time hint chip, in its own window beside the bubble so the bubble window keeps its size.
 * It doesn't take touches.
 */
internal class HintWindow(private val service: AccessibilityService, private val windowManager: WindowManager) {
    private var view: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null

    fun show(bubble: BubblePosition, placement: BubblePlacement, screen: ScreenSize) {
        val owner = OverlayLifecycleOwner().also { lifecycleOwner = it }
        val composeView = ComposeView(service).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { PowerButtonTheme { BubbleHintChip() } }
        }
        owner.onShow()
        windowManager.addView(composeView, layoutParams(placement.hintAnchor(bubble, screen)))
        view = composeView
    }

    fun hide() {
        view?.let(windowManager::removeView)
        view = null
        lifecycleOwner?.onHide()
        lifecycleOwner = null
    }

    private fun layoutParams(anchor: BubblePlacement.HintAnchor) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        // Gravity.END measures x from the right edge, so the chip can end at the bubble's left side
        // without knowing its own width.
        gravity = Gravity.CENTER_VERTICAL or if (anchor.fromRight) Gravity.END else Gravity.START
        x = anchor.x
        y = anchor.centerY - screenCenterY
    }

    private val screenCenterY get() = service.resources.displayMetrics.heightPixels / 2
}
