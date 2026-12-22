package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.FakeDismissNotificationShadeUseCase
import com.feature.actions.domain.usecase.FakeObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.FakeRunActionUseCase
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TileClicksTest {
    private val runAction = FakeRunActionUseCase()
    private val serviceEnabled = FakeObserveServiceEnabledUseCase().apply { isEnabled.value = true }
    private val dismissShade = FakeDismissNotificationShadeUseCase()
    private var setupOpened = 0

    private fun TestScope.clicks() = TileClicks(runAction, serviceEnabled, dismissShade, backgroundScope) {
        setupOpened++
    }

    @Test
    fun theShadeClosesBeforeTheAction() = runTest {
        clicks().onClick(Action.LOCK)
        runCurrent()
        assertEquals(1, dismissShade.calls)
        assertEquals(emptyList<Action>(), runAction.actions)

        advanceTimeBy(TileClicks.SHADE_MILLIS + 1)

        assertEquals(listOf(Action.LOCK), runAction.actions)
    }

    @Test
    fun aScreenshotWaitsLongerForTheShade() = runTest {
        clicks().onClick(Action.SCREENSHOT)
        advanceTimeBy(TileClicks.SHADE_MILLIS + 1)
        assertEquals(emptyList<Action>(), runAction.actions)

        advanceTimeBy(TileClicks.SCREENSHOT_SHADE_MILLIS)

        assertEquals(listOf(Action.SCREENSHOT), runAction.actions)
    }

    @Test
    fun aShadeThatDidntCloseIsntWaitedFor() = runTest {
        dismissShade.closes = false

        clicks().onClick(Action.LOCK)
        runCurrent()

        assertEquals(listOf(Action.LOCK), runAction.actions)
    }

    @Test
    fun withTheServiceOffATapOpensSetup() = runTest {
        serviceEnabled.isEnabled.value = false

        clicks().onClick(Action.LOCK)
        advanceTimeBy(1_000)

        assertEquals(1, setupOpened)
        assertEquals(0, dismissShade.calls)
        assertEquals(emptyList<Action>(), runAction.actions)
    }
}
