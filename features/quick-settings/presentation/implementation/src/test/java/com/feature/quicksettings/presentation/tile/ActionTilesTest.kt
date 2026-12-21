package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionTilesTest {
    @Test
    fun everyActionHasATile() {
        val tiles = listOf(
            LockTileService(),
            PowerMenuTileService(),
            VolumeUpTileService(),
            VolumeDownTileService(),
            MuteTileService(),
            ScreenshotTileService()
        )

        assertEquals(Action.entries, tiles.map { it.tileAction })
    }
}
