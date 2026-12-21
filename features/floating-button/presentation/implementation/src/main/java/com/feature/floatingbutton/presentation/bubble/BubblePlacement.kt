package com.feature.floatingbutton.presentation.bubble

import com.feature.floatingbutton.data.bubble.BubblePosition

/** The space the bubble window can move in, in pixels. */
internal data class ScreenSize(val width: Int, val height: Int)

/**
 * Where the bubble window goes. Positions are the window's top-left corner; [bubbleWidth] and
 * [bubbleHeight] are the window's size, so a bubble on the right edge has x = width - bubbleWidth.
 */
internal class BubblePlacement(private val bubbleWidth: Int, private val bubbleHeight: Int) {

    /** On the right edge, halfway down: where the bubble starts before it's first moved. */
    fun initial(screen: ScreenSize) =
        BubblePosition(x = rightEdge(screen), y = clampY((screen.height - bubbleHeight) / 2, screen))

    /** Follows a drag, kept fully on screen. */
    fun dragged(from: BubblePosition, dx: Float, dy: Float, screen: ScreenSize) = BubblePosition(
        x = (from.x + dx.toInt()).coerceIn(0, rightEdge(screen)),
        y = clampY(from.y + dy.toInt(), screen)
    )

    /** On release: snaps to the nearer side edge. */
    fun snapped(position: BubblePosition, screen: ScreenSize): BubblePosition {
        val nearerLeft = position.x + bubbleWidth / 2 < screen.width / 2
        return BubblePosition(x = if (nearerLeft) 0 else rightEdge(screen), y = clampY(position.y, screen))
    }

    /**
     * A saved position on a screen that may have rotated or resized. Saved positions are always on
     * a side edge, so a bubble that wasn't on the left stays on the right, and the height is kept
     * on screen.
     */
    fun restored(saved: BubblePosition, screen: ScreenSize) =
        BubblePosition(x = if (saved.x <= 0) 0 else rightEdge(screen), y = clampY(saved.y, screen))

    /**
     * Where the hint chip goes: beside the bubble, on the side away from the edge it sits on. When
     * [HintAnchor.fromRight], [HintAnchor.x] is the distance from the screen's right edge to the
     * chip's right side; otherwise it's from the left edge to the chip's left side.
     */
    fun hintAnchor(bubble: BubblePosition, screen: ScreenSize): HintAnchor {
        val centerY = bubble.y + bubbleHeight / 2
        val onRight = bubble.x + bubbleWidth / 2 >= screen.width / 2
        return if (onRight) {
            HintAnchor(fromRight = true, x = screen.width - bubble.x, centerY = centerY)
        } else {
            HintAnchor(fromRight = false, x = bubble.x + bubbleWidth, centerY = centerY)
        }
    }

    data class HintAnchor(val fromRight: Boolean, val x: Int, val centerY: Int)

    private fun rightEdge(screen: ScreenSize) = (screen.width - bubbleWidth).coerceAtLeast(0)

    private fun clampY(y: Int, screen: ScreenSize) = y.coerceIn(0, (screen.height - bubbleHeight).coerceAtLeast(0))
}
