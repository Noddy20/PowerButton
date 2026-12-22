package com.feature.home.presentation.home

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import androidx.annotation.RequiresApi
import com.core.designsystem.compose.PowerButtonIcons
import com.feature.actions.presentation.api.R as ActionsR
import com.feature.quicksettings.presentation.QuickSettingsTiles

/** How a request to add the Lock tile ended. */
internal enum class TileRequestOutcome {
    ADDED,
    ALREADY_ADDED,
    DECLINED,

    /** The system couldn't ask: the user adds the tiles by hand. */
    FAILED
}

/** Maps a StatusBarManager.requestAddTileService result code. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun tileRequestOutcome(result: Int): TileRequestOutcome = when (result) {
    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> TileRequestOutcome.ADDED
    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> TileRequestOutcome.ALREADY_ADDED
    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> TileRequestOutcome.DECLINED
    else -> TileRequestOutcome.FAILED
}

/**
 * Asks the system to add the Lock tile (API 33+); the other tiles are added from Quick Settings'
 * edit panel. Before API 33, and when the system can't ask, [onOutcome] gets FAILED.
 */
internal fun Context.requestAddLockTile(onOutcome: (TileRequestOutcome) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        onOutcome(TileRequestOutcome.FAILED)
        return
    }
    val statusBar = getSystemService(StatusBarManager::class.java) ?: return onOutcome(TileRequestOutcome.FAILED)
    statusBar.requestAddTileService(
        ComponentName(packageName, QuickSettingsTiles.LOCK_TILE_SERVICE),
        getString(ActionsR.string.action_lock),
        Icon.createWithResource(this, PowerButtonIcons.Lock),
        mainExecutor
    ) { result -> onOutcome(tileRequestOutcome(result)) }
}
