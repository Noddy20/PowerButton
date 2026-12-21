package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.service.ServiceSessionListener
import com.feature.floatingbutton.data.bubble.BubbleHintRepository
import com.feature.floatingbutton.data.bubble.BubblePositionRepository
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Shows the floating button while the service is connected and the floating button setting is on.
 * The window comes from the service, so it needs neither SYSTEM_ALERT_WINDOW nor a foreground
 * service. Both callbacks run on the main thread.
 */
internal class FloatingButtonOverlay(
    private val settings: FloatingButtonSettingsRepository,
    private val positions: BubblePositionRepository,
    private val hints: BubbleHintRepository,
    private val windowFactory: OverlayWindowFactory,
    private val dispatchers: DispatchersProvider
) : ServiceSessionListener {

    private var session: CoroutineScope? = null
    private var window: OverlayWindow? = null

    override fun onConnected(service: AccessibilityService) {
        onDisconnected()
        val scope = CoroutineScope(SupervisorJob() + dispatchers.main).also { session = it }
        val overlay = windowFactory.create(service) { moved -> scope.launch { positions.save(moved) } }
        window = overlay
        scope.launch {
            settings.isEnabled.distinctUntilChanged().collect { enabled ->
                if (enabled) {
                    val showHint = !hints.isHintShown.first()
                    overlay.show(positions.position.first(), showHint)
                    if (showHint) hints.setHintShown()
                } else {
                    overlay.hide()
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
