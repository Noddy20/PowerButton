package com.feature.onboarding.data.repository

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow

internal class OnboardingRepositoryImpl(private val preference: Preference) : OnboardingRepository {

    override val isCompleted: Flow<Boolean> = preference.getValueFlow(KEY, false)

    override suspend fun setCompleted() {
        preference.setValue(KEY, true)
    }

    private companion object {
        val KEY = PreferencesKey.BooleanKey("onboarding_completed")
    }
}
