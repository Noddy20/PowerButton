package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
internal class LockTileService : ActionTileService() {
    override val action = Action.LOCK
}
