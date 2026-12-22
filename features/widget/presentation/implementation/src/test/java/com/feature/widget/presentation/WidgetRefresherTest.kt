package com.feature.widget.presentation

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.model.Action
import com.feature.settings.domain.usecase.FakeObserveShownActionsUseCase
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetRefresherTest : BaseCoroutineUnitTest() {
    @Test
    fun widgetsRedrawAtStartAndWhenThePickedActionsChange() = runTest(mainCoroutineRule.testDispatcher) {
        val shownActions = FakeObserveShownActionsUseCase()
        var refreshes = 0
        WidgetRefresher(shownActions, dispatchersProvider) { refreshes++ }.onAppStart()
        runCurrent()
        assertEquals(1, refreshes)

        shownActions.shown.value = listOf(Action.LOCK)
        runCurrent()
        shownActions.shown.value = listOf(Action.LOCK)
        runCurrent()

        assertEquals(2, refreshes)
    }
}
