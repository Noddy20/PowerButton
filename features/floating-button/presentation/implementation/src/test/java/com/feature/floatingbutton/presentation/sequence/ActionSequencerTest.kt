package com.feature.floatingbutton.presentation.sequence

import com.feature.actions.domain.model.Action
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionSequencerTest {
    private val events = mutableListOf<String>()

    private fun TestScope.sequencer() = ActionSequencer(
        showBubble = { events += "bubble at $currentTime" },
        run = { events += "${it.name} at $currentTime" }
    )

    @Test
    fun lockRunsRightAfterThePanelCollapses() = runTest {
        sequencer().onAction(Action.LOCK)

        assertEquals(listOf("bubble at 0", "LOCK at 0"), events)
    }

    @Test
    fun aScreenshotWaitsForThePanelToGoAndKeepsTheBubbleOutOfIt() = runTest {
        val sequencer = sequencer()
        launch { sequencer.onAction(Action.SCREENSHOT) }

        advanceTimeBy(199)
        runCurrent()
        assertEquals(emptyList<String>(), events)

        advanceTimeBy(2_000)
        assertEquals(listOf("SCREENSHOT at 200", "bubble at 1200"), events)
    }

    @Test
    fun theBubbleComesBackEvenIfTheScreenshotIsCancelled() = runTest {
        val sequencer = sequencer()
        val job = launch { sequencer.onAction(Action.SCREENSHOT) }
        advanceTimeBy(100)

        job.cancel()
        runCurrent()

        assertEquals(listOf("bubble at 100"), events)
    }
}
