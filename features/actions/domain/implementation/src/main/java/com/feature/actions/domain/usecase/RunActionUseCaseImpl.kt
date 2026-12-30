package com.feature.actions.domain.usecase

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.globalaction.GlobalActionOutcome
import com.feature.actions.data.screenshot.CountdownNotice
import com.feature.actions.data.screenshot.ScreenshotDelayRepository
import com.feature.actions.data.volume.VolumeController
import com.feature.actions.data.volume.VolumeDirection
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import com.feature.actions.domain.model.ScreenshotDelay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * A delayed screenshot returns once it's taken, so up to the longest delay later. The floating
 * button relies on that to keep its bubble hidden until the capture; the other callers don't wait
 * on the result for anything the user sees, and the service being off is reported at once.
 *
 * @param countdownScope runs a delayed screenshot. It outlives the caller, which may be gone
 * before the countdown ends: a tile service unbinds once the shade closes, and the app's screen
 * can close when the user leaves it to bring up what to capture.
 */
internal class RunActionUseCaseImpl(
    private val volumeController: VolumeController,
    private val globalActionController: GlobalActionController,
    private val screenshotDelay: ScreenshotDelayRepository,
    private val countdownNotice: CountdownNotice,
    private val countdownScope: CoroutineScope,
    private val dispatchersProvider: DispatchersProvider
) : RunActionUseCase {

    /** The screenshot counting down, if any. Only touched on the main thread. */
    private var countdown: Deferred<ActionResult>? = null

    // Main: performGlobalAction, the volume panel and the countdown toast are UI calls.
    override suspend fun invoke(action: Action): ActionResult = withContext(dispatchersProvider.main) {
        when (action) {
            Action.VOLUME_UP -> adjust(VolumeDirection.RAISE)
            Action.VOLUME_DOWN -> adjust(VolumeDirection.LOWER)
            Action.MUTE -> adjust(VolumeDirection.TOGGLE_MUTE)
            Action.LOCK -> perform(GlobalAction.LOCK_SCREEN)
            Action.POWER_MENU -> perform(GlobalAction.POWER_DIALOG)
            Action.SCREENSHOT -> screenshot()
        }
    }

    private suspend fun screenshot(): ActionResult {
        val wait = ScreenshotDelay.ofSeconds(screenshotDelay.delaySeconds.first())
        if (wait == ScreenshotDelay.OFF) return perform(GlobalAction.TAKE_SCREENSHOT)
        // Said before counting down: there's no point waiting for a screenshot that can't happen.
        if (!globalActionController.isServiceConnected.first()) return ActionResult.ServiceDisabled
        // A tap while one is counting down waits for that screenshot instead of taking another.
        countdown?.takeIf { it.isActive }?.let { return it.await() }
        return countdownScope.async {
            countdownNotice.show(wait.seconds)
            delay(wait.seconds * MILLIS_PER_SECOND - NOTICE_GONE_MILLIS)
            countdownNotice.dismiss()
            delay(NOTICE_GONE_MILLIS)
            perform(GlobalAction.TAKE_SCREENSHOT)
        }.also { countdown = it }.await()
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

    companion object {
        private const val MILLIS_PER_SECOND = 1_000L

        /** Before the capture the notice is taken away, and this long is left for it to fade out. */
        const val NOTICE_GONE_MILLIS = 500L
    }
}
