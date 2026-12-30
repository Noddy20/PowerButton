package com.feature.actions.domain.model

/** How long a screenshot waits after its button is tapped, so the user can bring up what to capture. */
enum class ScreenshotDelay(val seconds: Int) {
    OFF(0),
    THREE(3),
    FIVE(5),
    TEN(10);

    companion object {
        /** The delay stored as [seconds]. A value this version doesn't offer is off, so a screenshot is never held up by surprise. */
        fun ofSeconds(seconds: Int): ScreenshotDelay = entries.firstOrNull { it.seconds == seconds } ?: OFF
    }
}
