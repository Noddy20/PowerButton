package com.feature.actions.data.volume

import android.media.AudioManager
import android.util.Log
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mockStatic
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class VolumeControllerImplTest {
    private val audioManager: AudioManager = mock()
    private val controller = VolumeControllerImpl(audioManager)

    @Test
    fun eachDirectionAdjustsTheDefaultStreamAndShowsThePanel() {
        val expected = mapOf(
            VolumeDirection.RAISE to AudioManager.ADJUST_RAISE,
            VolumeDirection.LOWER to AudioManager.ADJUST_LOWER,
            VolumeDirection.TOGGLE_MUTE to AudioManager.ADJUST_TOGGLE_MUTE,
            VolumeDirection.SHOW_PANEL to AudioManager.ADJUST_SAME
        )
        expected.forEach { (direction, adjust) ->
            assertTrue(controller.adjust(direction))
            verify(audioManager).adjustSuggestedStreamVolume(
                adjust,
                AudioManager.USE_DEFAULT_STREAM_TYPE,
                AudioManager.FLAG_SHOW_UI
            )
        }
    }

    @Test
    fun aRefusedChangeReturnsFalse() {
        whenever(audioManager.adjustSuggestedStreamVolume(any(), any(), any()))
            .doThrow(SecurityException("Not allowed to change Do Not Disturb state"))

        // The refusal is logged, and android.util.Log is only a stub in JVM tests.
        mockStatic(Log::class.java).use {
            assertFalse(controller.adjust(VolumeDirection.TOGGLE_MUTE))
        }
    }
}
