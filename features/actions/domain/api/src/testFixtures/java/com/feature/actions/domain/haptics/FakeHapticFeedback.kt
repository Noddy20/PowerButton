package com.feature.actions.domain.haptics

/** Runs the haptic while [isEnabled], like the real one, and counts the runs in [performed]. */
class FakeHapticFeedback(var isEnabled: Boolean = true) : HapticFeedback {
    var performed = 0
        private set

    override fun perform(haptic: () -> Unit) {
        if (!isEnabled) return
        performed++
        haptic()
    }
}
