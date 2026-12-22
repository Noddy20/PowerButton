package com.feature.quicksettings.presentation.tile

import com.feature.quicksettings.presentation.QuickSettingsTiles
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickSettingsTilesTest {
    @Test
    fun theLockTileNameMatchesItsService() {
        assertEquals(LockTileService::class.java.name, QuickSettingsTiles.LOCK_TILE_SERVICE)
    }
}
