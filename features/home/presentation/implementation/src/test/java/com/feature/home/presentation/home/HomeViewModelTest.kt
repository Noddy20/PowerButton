package com.feature.home.presentation.home

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.FakeObserveServiceEnabledUseCase
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest : BaseCoroutineUnitTest() {
    private val serviceEnabled = FakeObserveServiceEnabledUseCase()

    @Test
    fun showsEveryActionInOrder() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = HomeViewModel(serviceEnabled)
        runCurrent()

        assertEquals(Action.entries, viewModel.currentState.actions)
    }

    @Test
    fun followsTheServiceState() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = HomeViewModel(serviceEnabled)
        runCurrent()
        assertFalse(viewModel.currentState.isServiceEnabled)

        serviceEnabled.isEnabled.value = true
        runCurrent()
        assertTrue(viewModel.currentState.isServiceEnabled)

        serviceEnabled.isEnabled.value = false
        runCurrent()
        assertFalse(viewModel.currentState.isServiceEnabled)
    }
}
