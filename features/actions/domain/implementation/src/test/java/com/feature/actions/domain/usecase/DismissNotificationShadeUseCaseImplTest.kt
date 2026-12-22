package com.feature.actions.domain.usecase

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.data.globalaction.FakeGlobalActionController
import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionOutcome
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DismissNotificationShadeUseCaseImplTest : BaseCoroutineUnitTest() {
    @Test
    fun closesTheShadeWithTheGlobalAction() = runTest(mainCoroutineRule.testDispatcher) {
        val controller = FakeGlobalActionController()

        val closed = DismissNotificationShadeUseCaseImpl(controller, dispatchersProvider)()

        assertEquals(listOf(GlobalAction.DISMISS_NOTIFICATION_SHADE), controller.calls)
        assertEquals(true, closed)
    }

    @Test
    fun reportsAShadeThatDidntClose() = runTest(mainCoroutineRule.testDispatcher) {
        val controller = FakeGlobalActionController().apply { outcome = GlobalActionOutcome.SERVICE_NOT_CONNECTED }

        assertEquals(false, DismissNotificationShadeUseCaseImpl(controller, dispatchersProvider)())
    }
}
