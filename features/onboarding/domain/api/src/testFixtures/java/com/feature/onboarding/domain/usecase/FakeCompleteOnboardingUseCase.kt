package com.feature.onboarding.domain.usecase

/** Counts calls in [calls]. */
class FakeCompleteOnboardingUseCase : CompleteOnboardingUseCase {
    var calls = 0
        private set

    override suspend fun invoke() {
        calls++
    }
}
