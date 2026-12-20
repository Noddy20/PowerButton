package com.feature.actions.domain.model

/** A hardware-button action PowerButton can run from the screen. */
enum class Action {
    LOCK,
    POWER_MENU,
    VOLUME_UP,
    VOLUME_DOWN,
    MUTE,
    SCREENSHOT
    ;

    /** Lock, power menu and screenshot go through the Accessibility service; volume doesn't. */
    val needsService: Boolean
        get() = this == LOCK || this == POWER_MENU || this == SCREENSHOT
}
