package com.feature.home.presentation.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.core.designsystem.compose.PowerButtonIcons
import com.feature.actions.domain.model.Action
import com.feature.home.presentation.R

@get:StringRes
internal val Action.labelRes: Int
    get() = when (this) {
        Action.LOCK -> R.string.home_action_lock
        Action.POWER_MENU -> R.string.home_action_power_menu
        Action.VOLUME_UP -> R.string.home_action_volume_up
        Action.VOLUME_DOWN -> R.string.home_action_volume_down
        Action.MUTE -> R.string.home_action_mute
        Action.SCREENSHOT -> R.string.home_action_screenshot
    }

@get:DrawableRes
internal val Action.iconRes: Int
    get() = when (this) {
        Action.LOCK -> PowerButtonIcons.Lock
        Action.POWER_MENU -> PowerButtonIcons.Power
        Action.VOLUME_UP -> PowerButtonIcons.VolumeUp
        Action.VOLUME_DOWN -> PowerButtonIcons.VolumeDown
        Action.MUTE -> PowerButtonIcons.Mute
        Action.SCREENSHOT -> PowerButtonIcons.Screenshot
    }
