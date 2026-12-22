package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionTilesTest {
    private val tiles = listOf(
        LockTileService(),
        PowerMenuTileService(),
        VolumeUpTileService(),
        VolumeDownTileService(),
        MuteTileService(),
        ScreenshotTileService()
    )

    @Test
    fun everyActionHasATile() {
        assertEquals(Action.entries, tiles.map { it.action })
    }

    @Test
    fun everyTileIsDeclaredInTheManifest() {
        // Unit tests run in the module's folder. A tile missing here never shows in the tile picker.
        val manifest = File("src/main/AndroidManifest.xml").readText()

        tiles.forEach { tile ->
            assertTrue(tile.javaClass.name, manifest.contains("android:name=\"${tile.javaClass.name}\""))
        }
    }
}
