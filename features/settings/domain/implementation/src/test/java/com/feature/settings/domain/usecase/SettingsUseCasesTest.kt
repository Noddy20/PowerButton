package com.feature.settings.domain.usecase

import com.feature.actions.data.haptics.FakeHapticsSettingRepository
import com.feature.actions.data.screenshot.FakeScreenshotDelayRepository
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ScreenshotDelay
import com.feature.settings.data.repository.FakeActionsShownRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsUseCasesTest {
    private val actionsShown = FakeActionsShownRepository()
    private val haptics = FakeHapticsSettingRepository()
    private val screenshotDelay = FakeScreenshotDelayRepository()

    @Test
    fun everyActionIsShownUntilTheUserPicks() = runTest {
        assertEquals(Action.entries, ObserveShownActionsUseCaseImpl(actionsShown)().first())
    }

    @Test
    fun thePickedActionsAreShownInActionOrder() = runTest {
        SetShownActionsUseCaseImpl(actionsShown)(setOf(Action.SCREENSHOT, Action.LOCK))

        assertEquals(setOf("SCREENSHOT", "LOCK"), actionsShown.shownActionNames.value)
        assertEquals(listOf(Action.LOCK, Action.SCREENSHOT), ObserveShownActionsUseCaseImpl(actionsShown)().first())
    }

    @Test
    fun unknownStoredNamesAreIgnored() = runTest {
        actionsShown.shownActionNames.value = setOf("MUTE", "FLASHLIGHT")

        assertEquals(listOf(Action.MUTE), ObserveShownActionsUseCaseImpl(actionsShown)().first())
    }

    @Test
    fun anEmptyPickIsRefused() = runTest {
        assertFalse(SetShownActionsUseCaseImpl(actionsShown)(emptySet()))
        assertTrue(actionsShown.shownActionNames.value.isEmpty())
    }

    @Test
    fun hapticsFollowTheSetting() = runTest {
        assertTrue(ObserveHapticsEnabledUseCaseImpl(haptics)().first())

        SetHapticsEnabledUseCaseImpl(haptics)(false)

        assertFalse(ObserveHapticsEnabledUseCaseImpl(haptics)().first())
    }

    @Test
    fun theScreenshotDelayIsOffUntilTheUserPicks() = runTest {
        assertEquals(ScreenshotDelay.OFF, ObserveScreenshotDelayUseCaseImpl(screenshotDelay)().first())
    }

    @Test
    fun aPickedScreenshotDelayIsStoredAsSeconds() = runTest {
        SetScreenshotDelayUseCaseImpl(screenshotDelay)(ScreenshotDelay.TEN)

        assertEquals(10, screenshotDelay.delaySeconds.value)
        assertEquals(ScreenshotDelay.TEN, ObserveScreenshotDelayUseCaseImpl(screenshotDelay)().first())
    }
}
