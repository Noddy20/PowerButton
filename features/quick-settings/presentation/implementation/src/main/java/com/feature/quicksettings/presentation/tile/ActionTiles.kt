package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import dagger.hilt.android.AndroidEntryPoint

// One service per tile, as the system adds tiles by service. The manifest declares each one.

@AndroidEntryPoint
internal class LockTileService : ActionTileService() {
    override val action = Action.LOCK
}

@AndroidEntryPoint
internal class PowerMenuTileService : ActionTileService() {
    override val action = Action.POWER_MENU
}

@AndroidEntryPoint
internal class VolumeUpTileService : ActionTileService() {
    override val action = Action.VOLUME_UP
}

@AndroidEntryPoint
internal class VolumeDownTileService : ActionTileService() {
    override val action = Action.VOLUME_DOWN
}

@AndroidEntryPoint
internal class MuteTileService : ActionTileService() {
    override val action = Action.MUTE
}

@AndroidEntryPoint
internal class ScreenshotTileService : ActionTileService() {
    override val action = Action.SCREENSHOT
}
