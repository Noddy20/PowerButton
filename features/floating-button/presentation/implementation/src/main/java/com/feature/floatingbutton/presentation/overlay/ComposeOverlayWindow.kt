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
import com.feature.floatingbutton.presentation.bubble.FloatingBubble

/** The overlay as a ComposeView in a TYPE_ACCESSIBILITY_OVERLAY window of [service]. */
internal class ComposeOverlayWindow(private val service: AccessibilityService) : OverlayWindow {

    private val windowManager = service.getSystemService(WindowManager::class.java)
    private var view: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null

    override fun show() {
        if (view != null) return
        val owner = OverlayLifecycleOwner().also { lifecycleOwner = it }
        val composeView = ComposeView(service).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { PowerButtonTheme { FloatingBubble() } }
        }
        owner.onShow()
        windowManager.addView(composeView, layoutParams())
        view = composeView
    }

    override fun hide() {
        view?.let(windowManager::removeView)
        view = null
        lifecycleOwner?.onHide()
        lifecycleOwner = null
    }

    private fun layoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        // Touches outside the bubble go to the app below, and the bubble never takes the keyboard.
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        PixelFormat.TRANSLUCENT
    ).apply {
        // On the right edge, halfway down, until the bubble can be dragged.
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
    }
}
