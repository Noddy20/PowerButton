package com.feature.actions.domain.usecase

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.globalaction.GlobalActionOutcome
import com.feature.actions.data.volume.VolumeController
import com.feature.actions.data.volume.VolumeDirection
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RunActionUseCaseImplTest : BaseCoroutineUnitTest() {
    private val volume = FakeVolumeController()
    private val globalActions = FakeGlobalActionController()

    private fun useCase() = RunActionUseCaseImpl(volume, globalActions, dispatchersProvider)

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
}

private class FakeVolumeController : VolumeController {
    val calls = mutableListOf<VolumeDirection>()
    var accepts = true

    override fun adjust(direction: VolumeDirection): Boolean {
        calls += direction
        return accepts
    }
}

private class FakeGlobalActionController : GlobalActionController {
    val calls = mutableListOf<GlobalAction>()
    var outcome = GlobalActionOutcome.DONE
    override val isServiceConnected: Flow<Boolean> = flowOf(true)

    override fun perform(action: GlobalAction): GlobalActionOutcome {
        calls += action
        return outcome
    }
}
