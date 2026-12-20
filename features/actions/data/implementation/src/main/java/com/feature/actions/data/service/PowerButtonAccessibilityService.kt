package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Runs lock, power menu and screenshot through performGlobalAction. It asks for no events and
 * can't read window content (res/xml/accessibility_service_config.xml).
 */
@AndroidEntryPoint
internal class PowerButtonAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var holder: AccessibilityServiceHolder

    override fun onServiceConnected() {
        super.onServiceConnected()
        holder.onConnected(this)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        holder.onDisconnected()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        holder.onDisconnected()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit
}
