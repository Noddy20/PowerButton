package com.feature.onboarding.domain.usecase

import com.feature.onboarding.data.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow

internal class ObserveOnboardingCompletedUseCaseImpl(private val repository: OnboardingRepository) :
    ObserveOnboardingCompletedUseCase {
    override fun invoke(): Flow<Boolean> = repository.isCompleted
}
