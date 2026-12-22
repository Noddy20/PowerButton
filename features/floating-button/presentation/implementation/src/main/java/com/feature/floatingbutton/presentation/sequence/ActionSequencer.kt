package com.feature.floatingbutton.presentation.sequence

import com.feature.actions.domain.model.Action
import kotlinx.coroutines.delay

/**
 * Runs an action picked in the panel, which has already closed, with the bubble still hidden.
 * Most actions bring the bubble back first, so Lock happens with the panel already collapsed. A
 * screenshot keeps the bubble hidden while the panel's window disappears from the screen, and for
 * a moment after, because the system captures the screen after the call returns.
 */
internal class ActionSequencer(
    private val showBubble: () -> Unit,
    private val run: suspend (Action) -> Unit,
    private val beforeScreenshotMillis: Long = BEFORE_SCREENSHOT_MILLIS,
    private val afterScreenshotMillis: Long = AFTER_SCREENSHOT_MILLIS
) {
    suspend fun onAction(action: Action) {
        if (action != Action.SCREENSHOT) {
            showBubble()
            run(action)
            return
        }
        try {
            delay(beforeScreenshotMillis)
            run(action)
            delay(afterScreenshotMillis)
        } finally {
            showBubble()
        }
    }

    companion object {
        /** About two frames more than a window removal takes to reach the screen. */
        const val BEFORE_SCREENSHOT_MILLIS = 200L

        /** Long enough for the system to capture the screen after the screenshot call. */
        const val AFTER_SCREENSHOT_MILLIS = 1_000L
    }
}
