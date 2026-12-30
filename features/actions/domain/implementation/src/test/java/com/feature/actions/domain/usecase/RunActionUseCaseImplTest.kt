package com.feature.actions.domain.usecase

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.data.globalaction.FakeGlobalActionController
import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionOutcome
import com.feature.actions.data.screenshot.FakeCountdownNotice
import com.feature.actions.data.screenshot.FakeScreenshotDelayRepository
import com.feature.actions.data.volume.FakeVolumeController
import com.feature.actions.data.volume.VolumeDirection
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RunActionUseCaseImplTest : BaseCoroutineUnitTest() {
    private val volume = FakeVolumeController()
    private val globalActions = FakeGlobalActionController()

    private val screenshotDelay = FakeScreenshotDelayRepository()
    private val notice = FakeCountdownNotice()

    // The countdown runs in the test's background scope, on the same virtual clock.
    private fun TestScope.useCase() = RunActionUseCaseImpl(
        volumeController = volume,
        globalActionController = globalActions,
        screenshotDelay = screenshotDelay,
        countdownNotice = notice,
        countdownScope = backgroundScope,
        dispatchersProvider = dispatchersProvider
    )

    @Test
    fun volumeActionsAdjustTheVolume() = runTest(mainCoroutineRule.testDispatcher) {
        val runAction = useCase()

        assertEquals(ActionResult.Done, runAction(Action.VOLUME_UP))
        assertEquals(ActionResult.Done, runAction(Action.VOLUME_DOWN))
        assertEquals(ActionResult.Done, runAction(Action.MUTE))

        assertEquals(listOf(VolumeDirection.RAISE, VolumeDirection.LOWER, VolumeDirection.TOGGLE_MUTE), volume.calls)
        assertEquals(emptyList<GlobalAction>(), globalActions.calls)
    }

    @Test
    fun serviceActionsRunGlobalActions() = runTest(mainCoroutineRule.testDispatcher) {
        val runAction = useCase()

        assertEquals(ActionResult.Done, runAction(Action.LOCK))
        assertEquals(ActionResult.Done, runAction(Action.POWER_MENU))
        assertEquals(ActionResult.Done, runAction(Action.SCREENSHOT))

        assertEquals(
            listOf(GlobalAction.LOCK_SCREEN, GlobalAction.POWER_DIALOG, GlobalAction.TAKE_SCREENSHOT),
            globalActions.calls
        )
    }

    @Test
    fun serviceActionsWithoutTheServiceReportServiceDisabled() = runTest(mainCoroutineRule.testDispatcher) {
        globalActions.outcome = GlobalActionOutcome.SERVICE_NOT_CONNECTED

        assertEquals(ActionResult.ServiceDisabled, useCase()(Action.LOCK))
    }

    @Test
    fun refusalsReportFailed() = runTest(mainCoroutineRule.testDispatcher) {
        globalActions.outcome = GlobalActionOutcome.FAILED
        volume.accepts = false
        val runAction = useCase()

        assertEquals(ActionResult.Failed("global_action_refused"), runAction(Action.SCREENSHOT))
        assertEquals(ActionResult.Failed("volume_refused"), runAction(Action.MUTE))
    }

    @Test
    fun everyActionIsHandled() = runTest(mainCoroutineRule.testDispatcher) {
        val runAction = useCase()

        Action.entries.forEach { assertEquals(ActionResult.Done, runAction(it)) }
        assertEquals(Action.entries.count { it.needsService }, globalActions.calls.size)
        assertEquals(Action.entries.count { !it.needsService }, volume.calls.size)
    }

    @Test
    fun withTheDelayOffAScreenshotIsTakenAtOnce() = runTest(mainCoroutineRule.testDispatcher) {
        assertEquals(ActionResult.Done, useCase()(Action.SCREENSHOT))

        assertEquals(listOf(GlobalAction.TAKE_SCREENSHOT), globalActions.calls)
        assertEquals(emptyList<String>(), notice.calls)
    }

    @Test
    fun aDelayedScreenshotCountsDownAndClearsTheNoticeBeforeTheCapture() = runTest(mainCoroutineRule.testDispatcher) {
        screenshotDelay.delaySeconds.value = 3
        val result = async { useCase()(Action.SCREENSHOT) }

        runCurrent()
        assertEquals(listOf("show 3"), notice.calls)
        advanceTimeBy(3_000 - RunActionUseCaseImpl.NOTICE_GONE_MILLIS)
        runCurrent()
        assertEquals(listOf("show 3", "dismiss"), notice.calls)
        assertEquals(emptyList<GlobalAction>(), globalActions.calls)

        advanceTimeBy(RunActionUseCaseImpl.NOTICE_GONE_MILLIS)
        runCurrent()
        assertEquals(listOf(GlobalAction.TAKE_SCREENSHOT), globalActions.calls)
        assertEquals(ActionResult.Done, result.await())
    }

    @Test
    fun aDelayedScreenshotWithoutTheServiceDoesntCountDown() = runTest(mainCoroutineRule.testDispatcher) {
        screenshotDelay.delaySeconds.value = 5
        globalActions.isServiceConnected.value = false

        assertEquals(ActionResult.ServiceDisabled, useCase()(Action.SCREENSHOT))
        assertEquals(emptyList<String>(), notice.calls)
        assertEquals(emptyList<GlobalAction>(), globalActions.calls)
    }

    @Test
    fun theScreenshotIsTakenEvenIfTheCallerIsGoneBeforeTheCountdownEnds() = runTest(mainCoroutineRule.testDispatcher) {
        screenshotDelay.delaySeconds.value = 5
        val caller = launch { useCase()(Action.SCREENSHOT) }

        advanceTimeBy(1_000)
        caller.cancel()
        advanceTimeBy(5_000)
        runCurrent()

        assertEquals(listOf(GlobalAction.TAKE_SCREENSHOT), globalActions.calls)
    }

    @Test
    fun theDelayOnlyHoldsUpScreenshots() = runTest(mainCoroutineRule.testDispatcher) {
        screenshotDelay.delaySeconds.value = 10

        assertEquals(ActionResult.Done, useCase()(Action.LOCK))
        assertEquals(listOf(GlobalAction.LOCK_SCREEN), globalActions.calls)
        assertEquals(emptyList<String>(), notice.calls)
    }

    @Test
    fun aSecondTapDuringTheCountdownTakesNoSecondScreenshot() = runTest(mainCoroutineRule.testDispatcher) {
        screenshotDelay.delaySeconds.value = 5
        val runAction = useCase()
        val first = async { runAction(Action.SCREENSHOT) }
        advanceTimeBy(2_000)
        val second = async { runAction(Action.SCREENSHOT) }

        advanceTimeBy(3_000)
        runCurrent()

        assertEquals(ActionResult.Done, first.await())
        assertEquals(ActionResult.Done, second.await())
        assertEquals(listOf(GlobalAction.TAKE_SCREENSHOT), globalActions.calls)
        assertEquals(listOf("show 5", "dismiss"), notice.calls)

        // Once it's taken, the next tap counts down again.
        val third = async { runAction(Action.SCREENSHOT) }
        advanceTimeBy(5_000)
        runCurrent()
        assertEquals(ActionResult.Done, third.await())
        assertEquals(2, globalActions.calls.size)
    }
}
