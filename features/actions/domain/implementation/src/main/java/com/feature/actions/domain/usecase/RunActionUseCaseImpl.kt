package com.feature.actions.domain.usecase

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.globalaction.GlobalActionOutcome
import com.feature.actions.data.volume.VolumeController
import com.feature.actions.data.volume.VolumeDirection
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import kotlinx.coroutines.withContext

internal class RunActionUseCaseImpl(
    private val volumeController: VolumeController,
    private val globalActionController: GlobalActionController,
    private val dispatchersProvider: DispatchersProvider
) : RunActionUseCase {

    // Main: performGlobalAction and the volume panel are UI calls.
    override suspend fun invoke(action: Action): ActionResult = withContext(dispatchersProvider.main) {
        when (action) {
            Action.VOLUME_UP -> adjust(VolumeDirection.RAISE)
            Action.VOLUME_DOWN -> adjust(VolumeDirection.LOWER)
            Action.MUTE -> adjust(VolumeDirection.TOGGLE_MUTE)
            Action.LOCK -> perform(GlobalAction.LOCK_SCREEN)
            Action.POWER_MENU -> perform(GlobalAction.POWER_DIALOG)
            Action.SCREENSHOT -> perform(GlobalAction.TAKE_SCREENSHOT)
        }
    }

    private fun adjust(direction: VolumeDirection): ActionResult = if (volumeController.adjust(direction)) {
        ActionResult.Done
    } else {
        ActionResult.Failed("volume_refused")
    }

    private fun perform(action: GlobalAction): ActionResult = when (globalActionController.perform(action)) {
        GlobalActionOutcome.DONE -> ActionResult.Done
        GlobalActionOutcome.SERVICE_NOT_CONNECTED -> ActionResult.ServiceDisabled
        GlobalActionOutcome.FAILED -> ActionResult.Failed("global_action_refused")
    }
}
