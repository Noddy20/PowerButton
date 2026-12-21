package com.feature.quicksettings.presentation.tile

import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.actions.presentation.iconRes
import com.feature.actions.presentation.labelRes
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * A Quick Settings tile that runs one [action]. The tile shows as inactive: it's a button, not a
 * switch. Subclasses are the services the manifest declares, one per action.
 */
internal abstract class ActionTileService : TileService() {

    @Inject
    lateinit var runAction: RunActionUseCase

    @Inject
    lateinit var dispatchers: DispatchersProvider

    protected abstract val action: Action

    // For tests: [action] is protected.
    internal val tileAction: Action get() = action

    private lateinit var scope: CoroutineScope
    private lateinit var clicks: TileClicks

    override fun onCreate() {
        super.onCreate()
        scope = CoroutineScope(SupervisorJob() + dispatchers.main)
        clicks = TileClicks(runAction, scope)
    }

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            label = getString(action.labelRes)
            icon = Icon.createWithResource(this@ActionTileService, action.iconRes)
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        clicks.onClick(action)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
