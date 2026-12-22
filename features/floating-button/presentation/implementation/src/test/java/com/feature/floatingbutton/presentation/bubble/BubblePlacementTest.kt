package com.feature.floatingbutton.presentation.bubble

import com.feature.floatingbutton.data.bubble.BubblePosition
import org.junit.Assert.assertEquals
import org.junit.Test

class BubblePlacementTest {
    private val placement = BubblePlacement(width = 200, height = 200)
    private val portrait = ScreenSize(width = 1080, height = 2200)
    private val landscape = ScreenSize(width = 2200, height = 1080)

    @Test
    fun startsOnTheRightEdgeHalfwayDown() {
        assertEquals(BubblePosition(x = 880, y = 1000), placement.initial(portrait))
    }

    @Test
    fun aDragStaysOnScreen() {
        val from = BubblePosition(x = 880, y = 1000)

        assertEquals(
            BubblePosition(x = 780, y = 1050),
            placement.dragged(from, dx = -100f, dy = 50f, screen = portrait)
        )
        assertEquals(BubblePosition(x = 0, y = 0), placement.dragged(from, dx = -5000f, dy = -5000f, screen = portrait))
        assertEquals(
            BubblePosition(x = 880, y = 2000),
            placement.dragged(from, dx = 5000f, dy = 5000f, screen = portrait)
        )
    }

    @Test
    fun releaseSnapsToTheNearerSide() {
        assertEquals(BubblePosition(x = 0, y = 500), placement.snapped(BubblePosition(x = 300, y = 500), portrait))
        assertEquals(BubblePosition(x = 880, y = 500), placement.snapped(BubblePosition(x = 500, y = 500), portrait))
    }

    @Test
    fun aSavedRightEdgeStaysOnTheRightAfterRotation() {
        // 880 is left of the landscape centre, but it was the portrait right edge.
        assertEquals(
            BubblePosition(x = 2000, y = 880),
            placement.restored(BubblePosition(x = 880, y = 1800), landscape)
        )
        assertEquals(BubblePosition(x = 0, y = 500), placement.restored(BubblePosition(x = 0, y = 500), landscape))
    }

    @Test
    fun theHintSitsOnTheSideAwayFromTheEdge() {
        assertEquals(
            BubblePlacement.HintAnchor(fromRight = true, x = 200, centerY = 1100),
            placement.hintAnchor(BubblePosition(x = 880, y = 1000), portrait)
        )
        assertEquals(
            BubblePlacement.HintAnchor(fromRight = false, x = 200, centerY = 600),
            placement.hintAnchor(BubblePosition(x = 0, y = 500), portrait)
        )
    }

    @Test
    fun aRestoredHeightIsKeptOnTheRotatedScreen() {
        val savedLow = BubblePosition(x = 880, y = 1900)

        assertEquals(BubblePosition(x = 2000, y = 880), placement.restored(savedLow, landscape))
    }

    @Test
    fun aScreenNarrowerOrShorterThanTheBubbleKeepsItAtZero() {
        val tiny = ScreenSize(width = 150, height = 150)

        assertEquals(BubblePosition(x = 0, y = 0), placement.initial(tiny))
        assertEquals(BubblePosition(x = 0, y = 0), placement.restored(BubblePosition(x = 880, y = 1000), tiny))
        assertEquals(BubblePosition(x = 0, y = 0), placement.dragged(BubblePosition(0, 0), 500f, 500f, tiny))
    }

    @Test
    fun theSideFollowsTheBubblesCentre() {
        assertEquals(true, placement.isOnRight(BubblePosition(x = 880, y = 0), portrait))
        assertEquals(false, placement.isOnRight(BubblePosition(x = 0, y = 0), portrait))
        // Mid-drag, just past the middle.
        assertEquals(true, placement.isOnRight(BubblePosition(x = 441, y = 0), portrait))
        assertEquals(false, placement.isOnRight(BubblePosition(x = 300, y = 0), portrait))
    }
}
