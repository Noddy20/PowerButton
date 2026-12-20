package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService
import javax.inject.Inject

/**
 * Tells the holder and every [ServiceSessionListener] when the service connects and disconnects.
 * onUnbind and onDestroy can both end a session; listeners hear about it once.
 */
internal class ServiceSession @Inject constructor(
    private val holder: AccessibilityServiceHolder,
    private val listeners: Set<@JvmSuppressWildcards ServiceSessionListener>
) {
    private var isConnected = false

    fun connect(service: AccessibilityService) {
        if (isConnected) return
        isConnected = true
        holder.onConnected(service)
        listeners.forEach { it.onConnected(service) }
    }

    fun disconnect() {
        if (!isConnected) return
        isConnected = false
        holder.onDisconnected()
        listeners.forEach { it.onDisconnected() }
    }
}
