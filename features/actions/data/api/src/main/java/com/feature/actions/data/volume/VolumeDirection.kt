package com.feature.actions.data.volume

enum class VolumeDirection {
    RAISE,
    LOWER,
    TOGGLE_MUTE,

    /** Leaves the volume as it is and only shows the system volume panel (the Volume tile). */
    SHOW_PANEL
}
