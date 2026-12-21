package com.feature.actions.domain.usecase

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.data.globalaction.FakeGlobalActionController
import com.feature.actions.data.globalaction.GlobalAction
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DismissNotificationShadeUseCaseImplTest : BaseCoroutineUnitTest() {
    @Test
    fun closesTheShadeWithTheGlobalAction() = runTest(mainCoroutineRule.testDispatcher) {
        val controller = FakeGlobalActionController()

        DismissNotificationShadeUseCaseImpl(controller, dispatchersProvider)()

        assertEquals(listOf(GlobalAction.DISMISS_NOTIFICATION_SHADE), controller.calls)
    }
}
