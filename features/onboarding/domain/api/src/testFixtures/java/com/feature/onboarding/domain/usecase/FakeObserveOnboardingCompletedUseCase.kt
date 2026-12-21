package com.feature.onboarding.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/** Emits [isCompleted]; set its value to change it. With [error] set, the flow throws it instead. */
class FakeObserveOnboardingCompletedUseCase(completed: Boolean = false) : ObserveOnboardingCompletedUseCase {
    val isCompleted = MutableStateFlow(completed)
    var error: Throwable? = null

    override fun invoke(): Flow<Boolean> = error?.let { failure -> flow { throw failure } } ?: isCompleted
}
