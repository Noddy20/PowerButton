package com.feature.actions.domain.haptics

/** Tap feedback that every entry point calls on tap, and that follows the haptic feedback setting. */
interface HapticFeedback {
    /**
     * Runs [haptic], the entry point's own haptic call such as
     * `view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)`, only while the setting is on.
     * It reads a cached value, so it never waits on storage.
     */
    fun perform(haptic: () -> Unit)
}
