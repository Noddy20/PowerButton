package com.feature.actions.data.globalaction

import android.accessibilityservice.AccessibilityService
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import com.core.logger.Logger
import com.feature.actions.data.service.AccessibilityServiceHolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class GlobalActionControllerImpl(
    private val holder: AccessibilityServiceHolder,
    private val sdkInt: Int = Build.VERSION.SDK_INT
) : GlobalActionController {

    @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    private val hasDismissShadeAction: Boolean get() = sdkInt >= Build.VERSION_CODES.S

    override val isServiceConnected: Flow<Boolean> = holder.service.map { it != null }.distinctUntilChanged()

    override fun perform(action: GlobalAction): GlobalActionOutcome {
        val service = holder.service.value ?: return GlobalActionOutcome.SERVICE_NOT_CONNECTED
        return if (service.performGlobalAction(action.toGlobalActionId())) {
            GlobalActionOutcome.DONE
        } else {
            Logger.w("performGlobalAction($action) returned false")
            GlobalActionOutcome.FAILED
        }
    }

    // Lock, power dialog and screenshot need API 28, which is minSdk. Lock keeps biometric unlock
    // working, unlike DevicePolicyManager.
    private fun GlobalAction.toGlobalActionId(): Int = when (this) {
        GlobalAction.LOCK_SCREEN -> AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN

        GlobalAction.POWER_DIALOG -> AccessibilityService.GLOBAL_ACTION_POWER_DIALOG

        GlobalAction.TAKE_SCREENSHOT -> AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT

        // The dismiss action needs API 31. Before it, Back closes the shade; callers ask for this
        // only while the shade is open, as GlobalAction.DISMISS_NOTIFICATION_SHADE says.
        GlobalAction.DISMISS_NOTIFICATION_SHADE -> if (hasDismissShadeAction) {
            AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE
        } else {
            AccessibilityService.GLOBAL_ACTION_BACK
        }
    }
}
