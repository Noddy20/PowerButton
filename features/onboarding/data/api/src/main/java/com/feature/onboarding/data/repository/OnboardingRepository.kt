package com.feature.onboarding.data.repository

import kotlinx.coroutines.flow.Flow

/** Whether the user finished onboarding (`onboarding_completed`, false by default). */
interface OnboardingRepository {
    val isCompleted: Flow<Boolean>

    suspend fun setCompleted()
}
