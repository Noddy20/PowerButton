package com.feature.quicksettings.presentation.tile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.DismissNotificationShadeUseCase
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.actions.presentation.iconRes
import com.feature.actions.presentation.labelRes
import com.feature.quicksettings.presentation.R
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * A Quick Settings tile that runs one [action]. The tile shows as inactive: it's a button, not a
 * switch. While the Accessibility service is off it says "Tap to set up", and a tap opens the app.
 * Subclasses are the services the manifest declares, one per action.
 */
internal abstract class ActionTileService : TileService() {

    @Inject
    lateinit var runAction: RunActionUseCase

    @Inject
    lateinit var observeServiceEnabled: ObserveServiceEnabledUseCase

    @Inject
    lateinit var dismissShade: DismissNotificationShadeUseCase

    @Inject
    lateinit var dispatchers: DispatchersProvider

    internal abstract val action: Action

    private lateinit var scope: CoroutineScope
    private lateinit var clicks: TileClicks
    private var listening: Job? = null

    override fun onCreate() {
        super.onCreate()
        scope = CoroutineScope(SupervisorJob() + dispatchers.main)
        clicks = TileClicks(runAction, observeServiceEnabled, dismissShade, scope, ::openApp)
    }

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            label = getString(action.labelRes)
            icon = Icon.createWithResource(this@ActionTileService, action.iconRes)
            state = Tile.STATE_INACTIVE
            updateTile()
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        // Follows the service while the shade is open, so turning it on clears "Tap to set up".
        listening?.cancel()
        listening = scope.launch {
            observeServiceEnabled().collect { isServiceOn ->
                qsTile?.apply {
                    subtitle = if (isServiceOn) null else getString(R.string.tile_set_up)
                    updateTile()
                }
            }
        }
    }

    override fun onStopListening() {
        listening?.cancel()
        listening = null
        super.onStopListening()
    }

    /** Opens PowerButton, where Home leads to turning the service on, and closes the shade. */
    private fun openApp() {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
        } else {
            startActivityAndCollapseBeforeApi34(intent)
        }
    }

    override fun onClick() {
        super.onClick()
        clicks.onClick(action)
    }

    // The Intent overload is the only way to open an activity and close the shade before API 34,
    // and it's only called there. Lint flags it whatever the version check.
    @Suppress("DEPRECATION")
    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun startActivityAndCollapseBeforeApi34(intent: Intent) = startActivityAndCollapse(intent)

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
