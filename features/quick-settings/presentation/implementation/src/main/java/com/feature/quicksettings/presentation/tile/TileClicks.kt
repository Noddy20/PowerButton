package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.DismissNotificationShadeUseCase
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.RunActionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Handles a tile tap, in [scope], which lives as long as the tile's service. With the
 * Accessibility service off it calls [openSetup]. Otherwise it closes the shade first and waits for
 * it to slide away, so the action happens on the screen below and a screenshot doesn't show it.
 */
internal class TileClicks(
    private val runAction: RunActionUseCase,
    private val observeServiceEnabled: ObserveServiceEnabledUseCase,
    private val dismissShade: DismissNotificationShadeUseCase,
    private val scope: CoroutineScope,
    private val openSetup: () -> Unit
) {
    fun onClick(action: Action) {
        scope.launch {
            if (!observeServiceEnabled().first()) {
                openSetup()
                return@launch
            }
            // Only a shade that's closing is worth waiting for; if it didn't close, the action runs
            // now and reports its own error.
            if (dismissShade()) delay(if (action == Action.SCREENSHOT) SCREENSHOT_SHADE_MILLIS else SHADE_MILLIS)
            runAction(action)
        }
    }

    companion object {
        /** About as long as the shade takes to close. */
        const val SHADE_MILLIS = 300L

        /** Longer for a screenshot, so no part of the shade is still on screen. */
        const val SCREENSHOT_SHADE_MILLIS = 600L
    }
}
