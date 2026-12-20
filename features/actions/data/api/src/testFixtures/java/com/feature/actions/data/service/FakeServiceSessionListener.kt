package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService

/** Records each callback in [events], as "connected" or "disconnected". */
class FakeServiceSessionListener : ServiceSessionListener {
    val events = mutableListOf<String>()

    override fun onConnected(service: AccessibilityService) {
        events += "connected"
    }

    override fun onDisconnected() {
        events += "disconnected"
    }
}
