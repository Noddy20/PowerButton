package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.RunActionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Runs a tile's action from a tap, in [scope], which lives as long as the tile's service. */
internal class TileClicks(private val runAction: RunActionUseCase, private val scope: CoroutineScope) {
    fun onClick(action: Action) {
        scope.launch { runAction(action) }
    }
}
