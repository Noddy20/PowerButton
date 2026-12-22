package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.core.designsystem.compose.PowerButtonTheme
import com.core.logger.Logger
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.data.bubble.BubbleSize
import com.feature.floatingbutton.presentation.R
import com.feature.floatingbutton.presentation.bubble.BubbleDragTracker
import com.feature.floatingbutton.presentation.bubble.BubblePlacement
import com.feature.floatingbutton.presentation.bubble.IdleFadingBubble
import com.feature.floatingbutton.presentation.bubble.ScreenSize

/**
 * The overlay as a ComposeView in a TYPE_ACCESSIBILITY_OVERLAY window of [service]. Dragging moves
 * the window, release snaps it to the nearer side and reports it to [onMoved], and a rotation or
 * resize keeps it on the same side. A tap swaps the bubble for the expanded panel.
 */
internal class ComposeOverlayWindow(
    private val service: AccessibilityService,
    private val callbacks: OverlayCallbacks
) : OverlayWindow {

    private val windowManager = service.getSystemService(WindowManager::class.java)
    private val params = layoutParams()
    private var view: TouchInterceptingLayout? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var position = BubblePosition(0, 0)
    private val touchCount = mutableIntStateOf(0)
    private val bubbleSize = mutableStateOf(BubbleSize.MEDIUM)
    private var hint: HintWindow? = null
    private val panel = PanelWindow(service, windowManager)
    private val dismissHintLater = Runnable(::dismissHint)
    private var longPress: Runnable? = null

    private val configurationCallbacks = object : ComponentCallbacks {
        override fun onConfigurationChanged(newConfig: Configuration) {
            if (view == null) return
            // The hint and the panel are placed for the old screen: close them, then keep the
            // bubble on its side of the new one.
            dismissHint()
            if (panel.isShown) collapse()
            moveTo(placement().restored(position, screen()))
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = Unit
    }

    override fun show(saved: BubblePosition?, showHint: Boolean): Boolean {
        if (view != null) return false
        val owner = OverlayLifecycleOwner().also { lifecycleOwner = it }
        val composeView = ComposeView(service).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                PowerButtonTheme { IdleFadingBubble(touchCount = touchCount.intValue, size = bubbleSize.value.dp.dp) }
            }
        }
        val bubbleView = TouchInterceptingLayout(service).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            addView(composeView)
            // A new size changes the window's size: keep it on its edge and on screen.
            addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                val resized = right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop
                if (resized && oldRight > oldLeft) moveTo(placement().restored(position, screen()))
            }
            setOnTouchListener(touchListener())
        }
        owner.onShow()
        val start = saved?.let { placement().restored(it, screen()) } ?: placement().initial(screen())
        position = start
        params.x = start.x
        params.y = start.y
        try {
            windowManager.addView(bubbleView, params)
        } catch (e: WindowManager.BadTokenException) {
            // The service is going away; it reconnects, and shows the bubble again, later.
            Logger.w("Floating button not shown", e)
            owner.onHide()
            lifecycleOwner = null
            return false
        }
        view = bubbleView
        service.registerComponentCallbacks(configurationCallbacks)
        if (!showHint) return false
        hint = HintWindow(service, windowManager).also { it.show(position, placement(), screen()) }
        bubbleView.postDelayed(dismissHintLater, HINT_MILLIS)
        return true
    }

    private fun dismissHint() {
        view?.removeCallbacks(dismissHintLater)
        hint?.hide()
        hint = null
    }

    override fun hide() {
        val shown = view ?: return
        dismissHint()
        longPress?.let(shown::removeCallbacks)
        panel.hide()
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
            onTap = ::expand,
            onLongPress = {
                // Skipped if the bubble was hidden, for example by the setting, while held.
                view?.let { bubble ->
                    tapHaptic(bubble)
                    Toast.makeText(service, R.string.floating_button_hidden, Toast.LENGTH_SHORT).show()
                    callbacks.onLongPress()
                }
            }
        )
        val longPress = Runnable { tracker.longPress() }.also { this.longPress = it }
        return View.OnTouchListener { touched, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    touchCount.intValue++
                    dismissHint()
                    dragStart = position
                    tracker.down(event.rawX, event.rawY)
                    touched.postDelayed(longPress, ViewConfiguration.getLongPressTimeout().toLong())
                }

                MotionEvent.ACTION_MOVE -> tracker.move(event.rawX, event.rawY)

                // A new count restarts the idle fade, so it starts when the touch ends.
                MotionEvent.ACTION_UP -> {
                    touchCount.intValue++
                    touched.removeCallbacks(longPress)
                    if (tracker.up()) touched.performClick()
                }

                MotionEvent.ACTION_CANCEL -> {
                    touchCount.intValue++
                    touched.removeCallbacks(longPress)
                    tracker.cancel()
                }
            }
            true
        }
    }

    private fun settle() {
        val snapped = placement().snapped(position, screen())
        moveTo(snapped)
        callbacks.onMoved(snapped)
    }

    private fun expand() {
        val bubble = view ?: return
        dismissHint()
        tapHaptic(bubble)
        // In screen coordinates: the panel's full-screen window may be inset differently.
        val location = IntArray(2).also(bubble::getLocationOnScreen)
        val anchorScreenY = location[1] + bubble.height / 2
        val bubbleOnRight = placement().isOnRight(position, screen())
        bubble.visibility = View.GONE
        panel.show(
            actions = callbacks.shownActions,
            onRight = bubbleOnRight,
            anchorScreenY = anchorScreenY,
            onAction = { action ->
                panel.shownView?.let(::tapHaptic)
                panel.hide()
                callbacks.onAction(action)
            },
            onClose = ::collapse
        )
    }

    private fun collapse() {
        panel.hide()
        showBubble()
    }

    override fun setBubbleSize(size: BubbleSize) {
        bubbleSize.value = size
    }

    override fun showBubble() {
        view?.visibility = View.VISIBLE
    }

    private fun tapHaptic(target: View) =
        callbacks.onTapHaptic { target.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }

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
        val fallback = ((bubbleSize.value.dp + SHADOW_MARGIN_DP * 2) * service.resources.displayMetrics.density).toInt()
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
        /** The room left for the bubble's shadow on each side, as in FloatingBubble. */
        const val SHADOW_MARGIN_DP = 8

        /** How long the one-time hint stays, unless the bubble is touched first. */
        const val HINT_MILLIS = 4_000L
    }
}

/**
 * Holds the bubble's ComposeView and takes every touch before it. The bubble's Surface consumes
 * touches so they don't pass through it, and a view whose child consumes a touch never sees it in
 * its own touch listener; the drag, tap and long-press handling lives in this layout's listener.
 */
private class TouchInterceptingLayout(context: Context) : FrameLayout(context) {
    override fun onInterceptTouchEvent(event: MotionEvent): Boolean = true
}
