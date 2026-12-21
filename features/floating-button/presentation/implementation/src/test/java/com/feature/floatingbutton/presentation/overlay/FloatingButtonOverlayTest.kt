package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.floatingbutton.data.repository.FakeFloatingButtonSettingsRepository
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock

class FloatingButtonOverlayTest : BaseCoroutineUnitTest() {
    private val settings = FakeFloatingButtonSettingsRepository()
    private val windows = mutableListOf<RecordingWindow>()
    private val service = mock<AccessibilityService>()

    private fun overlay() = FloatingButtonOverlay(
        settings = settings,
        windowFactory = { RecordingWindow().also(windows::add) },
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

    /** Records show and hide calls. It is only meaningful in this test, so it stays private here. */
    private class RecordingWindow : OverlayWindow {
        val calls = mutableListOf<String>()

        override fun show() {
            calls += "show"
        }

        override fun hide() {
            calls += "hide"
        }
    }
}
