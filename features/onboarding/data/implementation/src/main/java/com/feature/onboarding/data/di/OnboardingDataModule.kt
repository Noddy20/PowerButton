package com.feature.onboarding.data.di

import com.core.storage.preference.Preference
import com.feature.onboarding.data.repository.OnboardingRepository
import com.feature.onboarding.data.repository.OnboardingRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object OnboardingDataModule {

    @Provides
    @Singleton
    fun providesOnboardingRepository(preference: Preference): OnboardingRepository =
        OnboardingRepositoryImpl(preference)
}
