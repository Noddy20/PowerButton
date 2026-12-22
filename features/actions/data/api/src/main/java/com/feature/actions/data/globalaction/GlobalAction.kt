package com.feature.actions.data.globalaction

/** System actions the Accessibility service performs with performGlobalAction. */
enum class GlobalAction {
    LOCK_SCREEN,
    POWER_DIALOG,
    TAKE_SCREENSHOT,

    /**
     * Closes the notification shade and Quick Settings. Ask for it only while the shade is open:
     * before API 31 it's sent as Back, which would otherwise reach the app on screen.
     */
    DISMISS_NOTIFICATION_SHADE
}
