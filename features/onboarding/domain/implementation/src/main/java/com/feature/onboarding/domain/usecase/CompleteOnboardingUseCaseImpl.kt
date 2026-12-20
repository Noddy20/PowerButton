package com.feature.onboarding.domain.usecase

import com.feature.onboarding.data.repository.OnboardingRepository

internal class CompleteOnboardingUseCaseImpl(private val repository: OnboardingRepository) :
    CompleteOnboardingUseCase {
    override suspend fun invoke() = repository.setCompleted()
}
