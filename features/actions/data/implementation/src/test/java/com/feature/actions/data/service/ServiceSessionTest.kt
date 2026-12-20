package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.mockito.kotlin.mock

class ServiceSessionTest {
    private val holder = AccessibilityServiceHolder()
    private val listener = RecordingListener()
    private val session = ServiceSession(holder, setOf(listener))
    private val service: AccessibilityService = mock()

    @Test
    fun connectPublishesTheServiceToTheHolderAndListeners() {
        session.connect(service)

        assertSame(service, holder.service.value)
        assertEquals(listOf("connected"), listener.events)
    }

    @Test
    fun disconnectIsReportedOnceForUnbindThenDestroy() {
        session.connect(service)
        session.disconnect()
        session.disconnect()

        assertNull(holder.service.value)
        assertEquals(listOf("connected", "disconnected"), listener.events)
    }

    @Test
    fun disconnectWithoutConnectDoesNothing() {
        session.disconnect()

        assertEquals(emptyList<String>(), listener.events)
    }

    @Test
    fun noListenersIsFine() {
        ServiceSession(holder, emptySet()).connect(service)

        assertSame(service, holder.service.value)
    }
}

private class RecordingListener : ServiceSessionListener {
    val events = mutableListOf<String>()

    override fun onConnected(service: AccessibilityService) {
        events += "connected"
    }

    override fun onDisconnected() {
        events += "disconnected"
    }
}
