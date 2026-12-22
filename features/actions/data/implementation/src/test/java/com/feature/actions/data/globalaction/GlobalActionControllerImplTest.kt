package com.feature.actions.data.globalaction

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.util.Log
import com.feature.actions.data.service.AccessibilityServiceHolder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mockStatic
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class GlobalActionControllerImplTest {
    private val holder = AccessibilityServiceHolder()
    private val service: AccessibilityService = mock()
    private val controller = GlobalActionControllerImpl(holder)

    @Test
    fun withoutTheServiceNothingRuns() = runTest {
        assertFalse(controller.isServiceConnected.first())
        assertEquals(GlobalActionOutcome.SERVICE_NOT_CONNECTED, controller.perform(GlobalAction.LOCK_SCREEN))
        verify(service, never()).performGlobalAction(any())
    }

    @Test
    fun eachActionMapsToItsGlobalAction() = runTest {
        whenever(service.performGlobalAction(any())).thenReturn(true)
        holder.onConnected(service)

        assertTrue(controller.isServiceConnected.first())
        mapOf(
            GlobalAction.LOCK_SCREEN to AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN,
            GlobalAction.POWER_DIALOG to AccessibilityService.GLOBAL_ACTION_POWER_DIALOG,
            GlobalAction.TAKE_SCREENSHOT to AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT
        ).forEach { (action, id) ->
            assertEquals(GlobalActionOutcome.DONE, controller.perform(action))
            verify(service).performGlobalAction(id)
        }
    }

    @Test
    fun aRefusedActionFails() {
        whenever(service.performGlobalAction(any())).thenReturn(false)
        holder.onConnected(service)

        // The refusal is logged, and android.util.Log is only a stub in JVM tests.
        mockStatic(Log::class.java).use {
            assertEquals(GlobalActionOutcome.FAILED, controller.perform(GlobalAction.POWER_DIALOG))
        }
    }

    @Test
    fun disconnectingStopsActions() = runTest {
        holder.onConnected(service)
        holder.onDisconnected()

        assertFalse(controller.isServiceConnected.first())
        assertEquals(GlobalActionOutcome.SERVICE_NOT_CONNECTED, controller.perform(GlobalAction.TAKE_SCREENSHOT))
    }

    @Test
    fun fromAndroid12TheShadeClosesWithTheGlobalAction() {
        whenever(service.performGlobalAction(any())).thenReturn(true)
        val controller = GlobalActionControllerImpl(holder, sdkInt = Build.VERSION_CODES.S)
        holder.onConnected(service)

        assertEquals(GlobalActionOutcome.DONE, controller.perform(GlobalAction.DISMISS_NOTIFICATION_SHADE))
        verify(service).performGlobalAction(AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
    }

    @Test
    fun beforeAndroid12TheShadeClosesWithBack() {
        whenever(service.performGlobalAction(any())).thenReturn(true)
        val controller = GlobalActionControllerImpl(holder, sdkInt = Build.VERSION_CODES.R)
        holder.onConnected(service)

        assertEquals(GlobalActionOutcome.DONE, controller.perform(GlobalAction.DISMISS_NOTIFICATION_SHADE))
        verify(service).performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
    }
}
