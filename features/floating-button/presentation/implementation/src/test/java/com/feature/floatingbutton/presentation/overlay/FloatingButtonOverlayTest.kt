package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.haptics.FakeHapticFeedback
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.FakeRunActionUseCase
import com.feature.floatingbutton.data.boot.FakeBootCountRepository
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.data.bubble.BubbleSize
import com.feature.floatingbutton.data.bubble.FakeBubbleHintRepository
import com.feature.floatingbutton.data.bubble.FakeBubblePositionRepository
import com.feature.floatingbutton.data.repository.FakeFloatingButtonSettingsRepository
import com.feature.settings.domain.usecase.FakeObserveShownActionsUseCase
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock

class FloatingButtonOverlayTest : BaseCoroutineUnitTest() {
    private val settings = FakeFloatingButtonSettingsRepository()
    private val positions = FakeBubblePositionRepository()
    private val hints = FakeBubbleHintRepository()
    private val runAction = FakeRunActionUseCase()
    private val haptics = FakeHapticFeedback()
    private val shownActions = FakeObserveShownActionsUseCase()
    private val bootCounts = FakeBootCountRepository()
    private var deviceBootCount: Int? = 5
    private val windows = mutableListOf<RecordingWindow>()
    private val service = mock<AccessibilityService>()

    private fun overlay() = FloatingButtonOverlay(
        settings = settings,
        positions = positions,
        hints = hints,
        runAction = runAction,
        hapticFeedback = haptics,
        observeShownActions = shownActions,
        bootCounts = bootCounts,
        bootCount = { deviceBootCount },
        windowFactory = { _, callbacks -> RecordingWindow(callbacks).also(windows::add) },
        dispatchers = dispatchersProvider
    )

    @Test
    fun showsOnlyWhileTheSettingIsOn() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()
        assertEquals(listOf("hide"), windows.single().calls)

        settings.setEnabled(true)
        runCurrent()
        settings.setEnabled(false)
        runCurrent()

        assertEquals(listOf("hide", "show", "hide"), windows.single().calls)
    }

    @Test
    fun disconnectingHidesItAndStopsFollowingTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setEnabled(true)
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()

        overlay.onDisconnected()
        settings.setEnabled(false)
        settings.setEnabled(true)
        runCurrent()

        assertEquals(listOf("show", "hide"), windows.single().calls)
    }

    @Test
    fun aNewConnectionReplacesTheOldWindow() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setEnabled(true)
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()

        overlay.onConnected(service)
        runCurrent()

        assertEquals(listOf("show", "hide"), windows[0].calls)
        assertEquals(listOf("show"), windows[1].calls)
    }

    @Test
    fun showsAtTheSavedPositionAndSavesWhereItIsMoved() = runTest(mainCoroutineRule.testDispatcher) {
        positions.save(BubblePosition(x = 0, y = 300))
        settings.setEnabled(true)
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()
        assertEquals(BubblePosition(x = 0, y = 300), windows.single().shownAt)

        windows.single().callbacks.onMoved(BubblePosition(x = 880, y = 900))
        runCurrent()

        assertEquals(BubblePosition(x = 880, y = 900), positions.position.value)
    }

    @Test
    fun theHintIsShownOnlyTheFirstTime() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        settings.setEnabled(true)
        runCurrent()
        settings.setEnabled(false)
        runCurrent()
        settings.setEnabled(true)
        runCurrent()

        assertEquals(listOf(true, false), windows.single().hintShown)
        assertEquals(true, hints.isHintShown.value)
    }

    @Test
    fun aPanelActionRunsTheAction() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()

        windows.single().callbacks.onAction(Action.VOLUME_UP)
        runCurrent()

        assertEquals(listOf(Action.VOLUME_UP), runAction.actions)
        assertEquals("showBubble", windows.single().calls.last())
    }

    @Test
    fun panelHapticsFollowTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        var vibrations = 0

        windows.single().callbacks.onTapHaptic { vibrations++ }
        haptics.isEnabled = false
        windows.single().callbacks.onTapHaptic { vibrations++ }

        assertEquals(1, vibrations)
    }

    @Test
    fun thePanelShowsTheActionsPickedInSettings() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()
        assertEquals(Action.entries, windows.single().callbacks.shownActions)

        shownActions.shown.value = listOf(Action.LOCK, Action.SCREENSHOT)
        runCurrent()

        assertEquals(listOf(Action.LOCK, Action.SCREENSHOT), windows.single().callbacks.shownActions)
    }

    @Test
    fun aLongPressHidesTheBubbleUntilItIsShownAgain() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setEnabled(true)
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()

        windows.single().callbacks.onLongPress()
        runCurrent()
        assertEquals(true, settings.isBubbleHidden.value)
        assertEquals(listOf("show", "hide"), windows.single().calls)

        settings.setBubbleHidden(false)
        runCurrent()
        assertEquals(listOf("show", "hide", "show"), windows.single().calls)
    }

    @Test
    fun theBubbleFollowsTheSizeSetting() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        runCurrent()

        settings.setBubbleSize(BubbleSize.LARGE)
        runCurrent()

        assertEquals(listOf(BubbleSize.MEDIUM, BubbleSize.LARGE), windows.single().sizes)
    }

    @Test
    fun aRestartWithStartOnBootOffHidesTheBubble() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setEnabled(true)
        settings.setStartOnBoot(false)
        bootCounts.count = 4

        overlay().onConnected(service)
        runCurrent()

        assertEquals(true, settings.isBubbleHidden.value)
        assertEquals(listOf("hide"), windows.single().calls)
        assertEquals(5, bootCounts.count)
    }

    @Test
    fun aRestartWhileTheButtonIsOffDoesntHideItForLater() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setStartOnBoot(false)
        bootCounts.count = 4

        overlay().onConnected(service)
        runCurrent()

        assertEquals(false, settings.isBubbleHidden.value)
        assertEquals(5, bootCounts.count)
    }

    @Test
    fun anUnreadableBootCountChangesNothing() = runTest(mainCoroutineRule.testDispatcher) {
        deviceBootCount = null
        settings.setEnabled(true)
        settings.setStartOnBoot(false)
        bootCounts.count = 4

        overlay().onConnected(service)
        runCurrent()

        assertEquals(false, settings.isBubbleHidden.value)
        assertEquals(4, bootCounts.count)
        assertEquals(listOf("show"), windows.single().calls)
    }

    @Test
    fun aHintThatCouldntShowIsTriedAgainNextTime() = runTest(mainCoroutineRule.testDispatcher) {
        val overlay = overlay()
        overlay.onConnected(service)
        windows.single().canShowHint = false
        settings.setEnabled(true)
        runCurrent()

        assertEquals(false, hints.isHintShown.value)
    }

    @Test
    fun aRestartWithStartOnBootOnShowsTheBubble() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setEnabled(true)
        bootCounts.count = 4

        overlay().onConnected(service)
        runCurrent()

        assertEquals(false, settings.isBubbleHidden.value)
        assertEquals(listOf("show"), windows.single().calls)
    }

    @Test
    fun reconnectingWithoutARestartKeepsTheBubble() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setEnabled(true)
        settings.setStartOnBoot(false)
        bootCounts.count = 5

        overlay().onConnected(service)
        runCurrent()

        assertEquals(false, settings.isBubbleHidden.value)
    }

    @Test
    fun theFirstConnectionOnlyRemembersTheBootCount() = runTest(mainCoroutineRule.testDispatcher) {
        settings.setStartOnBoot(false)

        overlay().onConnected(service)
        runCurrent()

        assertEquals(false, settings.isBubbleHidden.value)
        assertEquals(5, bootCounts.count)
    }

    /** Records show and hide calls. It is only meaningful in this test, so it stays private here. */
    private class RecordingWindow(val callbacks: OverlayCallbacks) : OverlayWindow {
        val calls = mutableListOf<String>()
        var shownAt: BubblePosition? = null
        val hintShown = mutableListOf<Boolean>()
        val sizes = mutableListOf<BubbleSize>()

        var canShowHint = true

        override fun show(saved: BubblePosition?, showHint: Boolean): Boolean {
            calls += "show"
            shownAt = saved
            hintShown += showHint
            return showHint && canShowHint
        }

        override fun hide() {
            calls += "hide"
        }

        override fun setBubbleSize(size: BubbleSize) {
            sizes += size
        }

        override fun showBubble() {
            calls += "showBubble"
        }
    }
}
