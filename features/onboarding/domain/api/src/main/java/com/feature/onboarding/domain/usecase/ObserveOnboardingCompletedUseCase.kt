package com.feature.onboarding.domain.usecase

import kotlinx.coroutines.flow.Flow

/** HomeActivity reads this to choose its start destination: onboarding or home. */
interface ObserveOnboardingCompletedUseCase {
    operator fun invoke(): Flow<Boolean>
}
