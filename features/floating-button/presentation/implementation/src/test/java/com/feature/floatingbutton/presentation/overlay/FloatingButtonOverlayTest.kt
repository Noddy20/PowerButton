package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.data.bubble.FakeBubbleHintRepository
import com.feature.floatingbutton.data.bubble.FakeBubblePositionRepository
import com.feature.floatingbutton.data.repository.FakeFloatingButtonSettingsRepository
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock

class FloatingButtonOverlayTest : BaseCoroutineUnitTest() {
    private val settings = FakeFloatingButtonSettingsRepository()
    private val positions = FakeBubblePositionRepository()
    private val hints = FakeBubbleHintRepository()
    private val windows = mutableListOf<RecordingWindow>()
    private val service = mock<AccessibilityService>()

    private fun overlay() = FloatingButtonOverlay(
        settings = settings,
        positions = positions,
        hints = hints,
        windowFactory = { _, onMoved -> RecordingWindow(onMoved).also(windows::add) },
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

        windows.single().onMoved(BubblePosition(x = 880, y = 900))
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

    /** Records show and hide calls. It is only meaningful in this test, so it stays private here. */
    private class RecordingWindow(val onMoved: (BubblePosition) -> Unit) : OverlayWindow {
        val calls = mutableListOf<String>()
        var shownAt: BubblePosition? = null
        val hintShown = mutableListOf<Boolean>()

        override fun show(saved: BubblePosition?, showHint: Boolean) {
            calls += "show"
            shownAt = saved
            hintShown += showHint
        }

        override fun hide() {
            calls += "hide"
        }
    }
}
