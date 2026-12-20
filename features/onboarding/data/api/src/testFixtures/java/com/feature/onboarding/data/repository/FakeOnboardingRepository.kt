package com.feature.onboarding.data.repository

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [OnboardingRepository] that starts not completed. */
class FakeOnboardingRepository : OnboardingRepository {
    override val isCompleted = MutableStateFlow(false)

    override suspend fun setCompleted() {
        isCompleted.value = true
    }
}
