package com.feature.floatingbutton.presentation.bubble

import org.junit.Assert.assertEquals
import org.junit.Test

class BubbleDragTrackerTest {
    private val events = mutableListOf<String>()
    private val tracker = BubbleDragTracker(
        touchSlop = 10f,
        onDrag = { dx, dy -> events += "drag ${dx.toInt()},${dy.toInt()}" },
        onDragEnd = { events += "end" },
        onTap = { events += "tap" },
        onLongPress = { events += "long press" }
    )

    @Test
    fun aSmallMovementIsATap() {
        tracker.down(100f, 100f)
        tracker.move(105f, 103f)
        tracker.up()

        assertEquals(listOf("tap"), events)
    }

    @Test
    fun aDragReportsTheTotalMovementFromTheStart() {
        tracker.down(100f, 100f)
        tracker.move(130f, 100f)
        tracker.move(160f, 140f)
        tracker.up()

        assertEquals(listOf("drag 30,0", "drag 60,40", "end"), events)
    }

    @Test
    fun aCancelledDragStillSettlesButACancelledTouchIsNotATap() {
        tracker.down(0f, 0f)
        tracker.move(50f, 0f)
        tracker.cancel()
        tracker.down(0f, 0f)
        tracker.cancel()

        assertEquals(listOf("drag 50,0", "end"), events)
    }

    @Test
    fun aLongPressIsNeitherATapNorADrag() {
        tracker.down(100f, 100f)
        tracker.longPress()
        tracker.move(300f, 100f)
        tracker.up()

        assertEquals(listOf("long press"), events)
    }

    @Test
    fun aDragIsNotALongPress() {
        tracker.down(100f, 100f)
        tracker.move(150f, 100f)
        tracker.longPress()
        tracker.up()

        assertEquals(listOf("drag 50,0", "end"), events)
    }

    @Test
    fun onlyATapReportsAClick() {
        tracker.down(100f, 100f)
        assertEquals(true, tracker.up())

        tracker.down(100f, 100f)
        tracker.move(160f, 100f)
        assertEquals(false, tracker.up())

        tracker.down(100f, 100f)
        tracker.longPress()
        assertEquals(false, tracker.up())
    }
}
