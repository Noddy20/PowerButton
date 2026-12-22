package com.feature.home.presentation.home

import android.app.StatusBarManager
import org.junit.Assert.assertEquals
import org.junit.Test

class TileRequestTest {
    @Test
    fun mapsEverySystemResult() {
        assertEquals(TileRequestOutcome.ADDED, tileRequestOutcome(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED))
        assertEquals(
            TileRequestOutcome.ALREADY_ADDED,
            tileRequestOutcome(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED)
        )
        // Declining isn't a failure: it mustn't open the help dialog.
        assertEquals(
            TileRequestOutcome.DECLINED,
            tileRequestOutcome(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED)
        )
        assertEquals(
            TileRequestOutcome.FAILED,
            tileRequestOutcome(StatusBarManager.TILE_ADD_REQUEST_ERROR_NO_STATUS_BAR_SERVICE)
        )
    }
}
