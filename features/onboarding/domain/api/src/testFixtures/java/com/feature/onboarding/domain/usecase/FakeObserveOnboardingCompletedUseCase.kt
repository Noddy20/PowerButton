package com.feature.onboarding.domain.usecase

import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [isCompleted]; set its value to change it. */
class FakeObserveOnboardingCompletedUseCase(completed: Boolean = false) : ObserveOnboardingCompletedUseCase {
    val isCompleted = MutableStateFlow(completed)

    override fun invoke() = isCompleted
}
