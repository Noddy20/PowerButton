package com.feature.actions.data.globalaction

/** System actions the Accessibility service performs with performGlobalAction. */
enum class GlobalAction {
    LOCK_SCREEN,
    POWER_DIALOG,
    TAKE_SCREENSHOT,

    /** Closes the notification shade and Quick Settings. */
    DISMISS_NOTIFICATION_SHADE
}
