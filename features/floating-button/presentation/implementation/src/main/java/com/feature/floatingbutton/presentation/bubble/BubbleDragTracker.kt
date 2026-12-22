package com.feature.floatingbutton.presentation.bubble

import kotlin.math.hypot

/**
 * Tells a drag from a tap on the bubble, in raw screen coordinates. They don't move with the
 * bubble's window, so each move is measured from where the finger went down.
 *
 * @param touchSlop how far, in pixels, the finger travels before a touch counts as a drag.
 * @param onDrag the total movement since the finger went down, while dragging.
 * @param onDragEnd the finger lifted after a drag.
 * @param onTap the finger lifted without dragging.
 * @param onLongPress the finger stayed down without dragging until [longPress] was called.
 */
internal class BubbleDragTracker(
    private val touchSlop: Float,
    private val onDrag: (dx: Float, dy: Float) -> Unit,
    private val onDragEnd: () -> Unit,
    private val onTap: () -> Unit,
    private val onLongPress: () -> Unit
) {
    private var downX = 0f
    private var downY = 0f
    private var isDown = false
    private var isDragging = false
    private var isLongPressed = false

    fun down(rawX: Float, rawY: Float) {
        downX = rawX
        downY = rawY
        isDown = true
        isDragging = false
        isLongPressed = false
    }

    /** The long-press timeout has passed since [down]: a long press, unless it became a drag. */
    fun longPress() {
        if (!isDown || isDragging || isLongPressed) return
        isLongPressed = true
        onLongPress()
    }

    fun move(rawX: Float, rawY: Float) {
        if (!isDown || isLongPressed) return
        val dx = rawX - downX
        val dy = rawY - downY
        if (!isDragging && hypot(dx, dy) > touchSlop) isDragging = true
        if (isDragging) onDrag(dx, dy)
    }

    /** The finger lifted. Returns true when it was a tap. */
    fun up(): Boolean {
        if (!isDown) return false
        isDown = false
        when {
            isLongPressed -> Unit

            isDragging -> onDragEnd()

            else -> {
                onTap()
                return true
            }
        }
        return false
    }

    /** The system took the touch away: a drag still settles, and nothing counts as a tap. */
    fun cancel() {
        if (!isDown) return
        isDown = false
        if (isDragging) onDragEnd()
    }
}
