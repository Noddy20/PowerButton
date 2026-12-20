package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tells the holder and every [ServiceSessionListener] when the service connects and disconnects.
 * onUnbind and onDestroy can both end a session; listeners hear about it once.
 *
 * The system can connect a new service instance before the old one is destroyed, for example
 * when the user turns the service off and on again. The session follows the newest instance, and
 * a late disconnect from an older one changes nothing.
 */
@Singleton
internal class ServiceSession @Inject constructor(
    private val holder: AccessibilityServiceHolder,
    private val listeners: Set<@JvmSuppressWildcards ServiceSessionListener>
) {
    private var current: AccessibilityService? = null

    fun connect(service: AccessibilityService) {
        if (current === service) return
        if (current != null) listeners.forEach { it.onDisconnected() }
        current = service
        holder.onConnected(service)
        listeners.forEach { it.onConnected(service) }
    }

    fun disconnect(service: AccessibilityService) {
        if (current !== service) return
        current = null
        holder.onDisconnected()
        listeners.forEach { it.onDisconnected() }
    }
}
