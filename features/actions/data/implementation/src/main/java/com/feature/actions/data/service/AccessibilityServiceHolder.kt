package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The connected PowerButton Accessibility service, or null while it's off. Executors reach the
 * service through this in-process holder, so no component has to be exported for them.
 */
@Singleton
internal class AccessibilityServiceHolder @Inject constructor() {
    private val mutableService = MutableStateFlow<AccessibilityService?>(null)
    val service: StateFlow<AccessibilityService?> = mutableService.asStateFlow()

    fun onConnected(service: AccessibilityService) {
        mutableService.value = service
    }

    fun onDisconnected() {
        mutableService.value = null
    }
}
