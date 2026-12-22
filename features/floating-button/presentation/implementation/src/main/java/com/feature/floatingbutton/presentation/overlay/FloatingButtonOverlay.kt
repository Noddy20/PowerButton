package com.feature.floatingbutton.presentation.overlay

import android.accessibilityservice.AccessibilityService
import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.service.ServiceSessionListener
import com.feature.actions.domain.haptics.HapticFeedback
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.floatingbutton.data.boot.BootCountRepository
import com.feature.floatingbutton.data.bubble.BubbleHintRepository
import com.feature.floatingbutton.data.bubble.BubblePosition
import com.feature.floatingbutton.data.bubble.BubblePositionRepository
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import com.feature.floatingbutton.presentation.sequence.ActionSequencer
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Shows the floating button while the service is connected, the floating button setting is on and
 * the bubble wasn't hidden with a long-press,
 * and runs the actions tapped in its panel.
 * The window comes from the service, so it needs neither SYSTEM_ALERT_WINDOW nor a foreground
 * service. Both callbacks run on the main thread.
 */
internal class FloatingButtonOverlay(
    private val settings: FloatingButtonSettingsRepository,
    private val positions: BubblePositionRepository,
    private val hints: BubbleHintRepository,
    private val runAction: RunActionUseCase,
    private val hapticFeedback: HapticFeedback,
    private val observeShownActions: ObserveShownActionsUseCase,
    private val bootCounts: BootCountRepository,
    private val bootCount: BootCount,
    private val windowFactory: OverlayWindowFactory,
    private val dispatchers: DispatchersProvider
) : ServiceSessionListener {

    private var session: CoroutineScope? = null
    private var window: OverlayWindow? = null
    private var shown: List<Action> = Action.entries
    private var sequencer: ActionSequencer? = null

    override fun onConnected(service: AccessibilityService) {
        onDisconnected()
        val scope = CoroutineScope(SupervisorJob() + dispatchers.main).also { session = it }
        val overlay = windowFactory.create(
            service,
            object : OverlayCallbacks {
                override val shownActions: List<Action> get() = shown

                override fun onMoved(position: BubblePosition) {
                    scope.launch { positions.save(position) }
                }

                override fun onAction(action: Action) {
                    val sequencer = sequencer ?: return
                    scope.launch { sequencer.onAction(action) }
                }

                override fun onLongPress() {
                    scope.launch { settings.setBubbleHidden(true) }
                }

                override fun onTapHaptic(haptic: () -> Unit) = hapticFeedback.perform(haptic)
            }
        )
        window = overlay
        sequencer = ActionSequencer(showBubble = overlay::showBubble, run = { runAction(it) })
        scope.launch { observeShownActions().collect { shown = it } }
        scope.launch { settings.bubbleSize.collect(overlay::setBubbleSize) }
        scope.launch {
            hideIfRestartedWithoutStartOnBoot(service)
            combine(settings.isEnabled, settings.isBubbleHidden) { enabled, hidden -> enabled && !hidden }
                .distinctUntilChanged()
                .collect { shown ->
                    if (shown) {
                        val showHint = !hints.isHintShown.first()
                        // Saved only once the user has seen it.
                        if (overlay.show(positions.position.first(), showHint)) hints.setHintShown()
                    } else {
                        overlay.hide()
                    }
                }
        }
    }

    /**
     * The system reconnects the service after a restart, which would bring the bubble back. With
     * start on boot off, a boot count that changed since the last connection hides the bubble
     * until the app is opened, the same as a long-press does.
     */
    private suspend fun hideIfRestartedWithoutStartOnBoot(service: AccessibilityService) {
        val current = bootCount.read(service) ?: return
        val last = bootCounts.lastBootCount()
        bootCounts.setLastBootCount(current)
        if (last == null || last == current) return
        // With the floating button off there's no bubble to keep away; hiding it now would keep it
        // away when the user turns the button on later.
        if (settings.isEnabled.first() && !settings.isStartOnBoot.first()) settings.setBubbleHidden(true)
    }

    override fun onDisconnected() {
        session?.cancel()
        session = null
        window?.hide()
        window = null
        sequencer = null
    }
}
