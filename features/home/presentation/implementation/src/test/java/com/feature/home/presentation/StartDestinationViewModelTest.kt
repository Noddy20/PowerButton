package com.feature.home.presentation

import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.home.presentation.navigation.HomeRoute
import com.feature.onboarding.domain.usecase.FakeObserveOnboardingCompletedUseCase
import com.feature.onboarding.presentation.navigation.OnboardingRoute
import java.io.IOException
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StartDestinationViewModelTest : BaseCoroutineUnitTest() {
    @Test
    fun firstLaunchStartsWithOnboarding() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = StartDestinationViewModel(FakeObserveOnboardingCompletedUseCase(completed = false))
        runCurrent()

        assertEquals(OnboardingRoute, viewModel.startDestination.value)
    }

    @Test
    fun completedOnboardingStartsWithHome() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = StartDestinationViewModel(FakeObserveOnboardingCompletedUseCase(completed = true))
        runCurrent()

        assertEquals(HomeRoute, viewModel.startDestination.value)
    }

    @Test
    fun theStartIsChosenOnlyOnce() = runTest(mainCoroutineRule.testDispatcher) {
        val completed = FakeObserveOnboardingCompletedUseCase(completed = false)
        val viewModel = StartDestinationViewModel(completed)
        runCurrent()

        completed.isCompleted.value = true
        runCurrent()

        assertEquals(OnboardingRoute, viewModel.startDestination.value)
    }

    @Test
    fun anUnreadableFlagStartsWithOnboarding() = runTest(mainCoroutineRule.testDispatcher) {
        val completed = FakeObserveOnboardingCompletedUseCase().apply { error = IOException("DataStore read failed") }
        val viewModel = StartDestinationViewModel(completed)
        runCurrent()

        assertEquals(OnboardingRoute, viewModel.startDestination.value)
    }
}
