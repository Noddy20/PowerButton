package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import android.content.ComponentCallbacks
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.presentation.bubble.BubbleDragTracker
import com.feature.floatingbutton.presentation.bubble.BubblePlacement
import com.feature.floatingbutton.presentation.bubble.FloatingBubble
import com.feature.floatingbutton.presentation.bubble.ScreenSize

/**
 * The overlay as a ComposeView in a TYPE_ACCESSIBILITY_OVERLAY window of [service]. Dragging moves
 * the window, release snaps it to the nearer side and reports it to [onMoved], and a rotation or
 * resize keeps it on the same side.
 */
internal class ComposeOverlayWindow(
    private val service: AccessibilityService,
    private val onMoved: (BubblePosition) -> Unit
) : OverlayWindow {

    private val windowManager = service.getSystemService(WindowManager::class.java)
    private val params = layoutParams()
    private var view: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var position = BubblePosition(0, 0)

    private val configurationCallbacks = object : ComponentCallbacks {
        override fun onConfigurationChanged(newConfig: Configuration) {
            if (view != null) moveTo(placement().restored(position, screen()))
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = Unit
    }

    override fun show(saved: BubblePosition?) {
        if (view != null) return
        val owner = OverlayLifecycleOwner().also { lifecycleOwner = it }
        val composeView = ComposeView(service).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { PowerButtonTheme { FloatingBubble() } }
            setOnTouchListener(touchListener())
        }
        owner.onShow()
        val start = saved?.let { placement().restored(it, screen()) } ?: placement().initial(screen())
        position = start
        params.x = start.x
        params.y = start.y
        windowManager.addView(composeView, params)
        view = composeView
        service.registerComponentCallbacks(configurationCallbacks)
    }

    override fun hide() {
        val shown = view ?: return
        service.unregisterComponentCallbacks(configurationCallbacks)
        windowManager.removeView(shown)
        view = null
        lifecycleOwner?.onHide()
        lifecycleOwner = null
    }

    /**
     * Drags use raw screen coordinates: they don't shift when the window moves under the finger,
     * which local coordinates do.
     */
    private fun touchListener(): View.OnTouchListener {
        var dragStart = position
        val tracker = BubbleDragTracker(
            touchSlop = ViewConfiguration.get(service).scaledTouchSlop.toFloat(),
            onDrag = { dx, dy -> moveTo(placement().dragged(dragStart, dx, dy, screen())) },
            onDragEnd = ::settle,
            // The panel that a tap opens isn't built yet.
            onTap = {}
        )
        return View.OnTouchListener { touched, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dragStart = position
                    tracker.down(event.rawX, event.rawY)
                }

                MotionEvent.ACTION_MOVE -> tracker.move(event.rawX, event.rawY)

                MotionEvent.ACTION_UP -> {
                    tracker.up()
                    touched.performClick()
                }

                MotionEvent.ACTION_CANCEL -> tracker.cancel()
            }
            true
        }
    }

    private fun settle() {
        val snapped = placement().snapped(position, screen())
        moveTo(snapped)
        onMoved(snapped)
    }

    private fun moveTo(target: BubblePosition) {
        position = target
        params.x = target.x
        params.y = target.y
        view?.let { windowManager.updateViewLayout(it, params) }
    }

    private fun screen(): ScreenSize {
        val metrics = service.resources.displayMetrics
        return ScreenSize(metrics.widthPixels, metrics.heightPixels)
    }

    // The window's own size once laid out; before that, the bubble's size in the composable.
    private fun placement(): BubblePlacement {
        val fallback = (BUBBLE_WINDOW_DP * service.resources.displayMetrics.density).toInt()
        val width = view?.width?.takeIf { it > 0 } ?: fallback
        val height = view?.height?.takeIf { it > 0 } ?: fallback
        return BubblePlacement(width, height)
    }

    private fun layoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        // Touches outside the bubble go to the app below, and the bubble never takes the keyboard.
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
    }

    private companion object {
        /** The 56 dp bubble plus its 8 dp shadow margin on each side. */
        const val BUBBLE_WINDOW_DP = 72
    }
}
