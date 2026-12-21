package com.feature.actions.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.core.designsystem.compose.PowerButtonIcons
import com.feature.actions.domain.model.Action
import com.feature.actions.presentation.api.R

/** The action's name on screen, the same wherever the action is offered. */
@get:StringRes
val Action.labelRes: Int
    get() = when (this) {
        Action.LOCK -> R.string.action_lock
        Action.POWER_MENU -> R.string.action_power_menu
        Action.VOLUME_UP -> R.string.action_volume_up
        Action.VOLUME_DOWN -> R.string.action_volume_down
        Action.MUTE -> R.string.action_mute
        Action.SCREENSHOT -> R.string.action_screenshot
    }

/** The action's icon, from the design system's icon set. */
@get:DrawableRes
val Action.iconRes: Int
    get() = when (this) {
        Action.LOCK -> PowerButtonIcons.Lock
        Action.POWER_MENU -> PowerButtonIcons.Power
        Action.VOLUME_UP -> PowerButtonIcons.VolumeUp
        Action.VOLUME_DOWN -> PowerButtonIcons.VolumeDown
        Action.MUTE -> PowerButtonIcons.Mute
        Action.SCREENSHOT -> PowerButtonIcons.Screenshot
    }
