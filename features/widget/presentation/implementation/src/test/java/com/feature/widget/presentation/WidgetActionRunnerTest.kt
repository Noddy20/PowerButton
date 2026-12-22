package com.feature.widget.presentation

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import com.feature.actions.domain.usecase.FakeRunActionUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetActionRunnerTest : BaseCoroutineUnitTest() {
    private val runAction = FakeRunActionUseCase()
    private var serviceOffShown = 0
    private val runner get() = WidgetActionRunner(runAction, dispatchersProvider) { serviceOffShown++ }

    @Test
    fun runsTheNamedAction() = runTest(mainCoroutineRule.testDispatcher) {
        runner.run(Action.LOCK.name)

        assertEquals(listOf(Action.LOCK), runAction.actions)
        assertEquals(0, serviceOffShown)
    }

    @Test
    fun withTheServiceOffItSaysSo() = runTest(mainCoroutineRule.testDispatcher) {
        runAction.result = { ActionResult.ServiceDisabled }

        runner.run(Action.MUTE.name)

        assertEquals(1, serviceOffShown)
    }

    @Test
    fun anUnknownOrMissingNameIsIgnored() = runTest(mainCoroutineRule.testDispatcher) {
        runner.run("FLASHLIGHT")
        runner.run(null)

        assertEquals(emptyList<Action>(), runAction.actions)
    }
}
