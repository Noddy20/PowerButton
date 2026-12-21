package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.service.ServiceSessionListener
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Shows the floating button while the service is connected and the floating button setting is on.
 * The window comes from the service, so it needs neither SYSTEM_ALERT_WINDOW nor a foreground
 * service. Both callbacks run on the main thread.
 */
internal class FloatingButtonOverlay(
    private val settings: FloatingButtonSettingsRepository,
    private val windowFactory: OverlayWindowFactory,
    private val dispatchers: DispatchersProvider
) : ServiceSessionListener {

    private var session: CoroutineScope? = null
    private var window: OverlayWindow? = null

    override fun onConnected(service: AccessibilityService) {
        onDisconnected()
        val overlay = windowFactory.create(service).also { window = it }
        session = CoroutineScope(SupervisorJob() + dispatchers.main).apply {
            launch {
                settings.isEnabled.distinctUntilChanged().collect { enabled ->
                    if (enabled) overlay.show() else overlay.hide()
                }
            }
        }
    }

    override fun onDisconnected() {
        session?.cancel()
        session = null
        window?.hide()
        window = null
    }
}
