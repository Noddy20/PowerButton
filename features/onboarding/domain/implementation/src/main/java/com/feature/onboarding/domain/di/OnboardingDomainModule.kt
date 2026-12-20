package com.feature.onboarding.domain.di

import com.feature.onboarding.data.repository.OnboardingRepository
import com.feature.onboarding.data.restricted.RestrictedSettingsRepository
import com.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import com.feature.onboarding.domain.usecase.CompleteOnboardingUseCaseImpl
import com.feature.onboarding.domain.usecase.ObserveOnboardingCompletedUseCase
import com.feature.onboarding.domain.usecase.ObserveOnboardingCompletedUseCaseImpl
import com.feature.onboarding.domain.usecase.ShouldOfferRestrictedSettingsHelpUseCase
import com.feature.onboarding.domain.usecase.ShouldOfferRestrictedSettingsHelpUseCaseImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object OnboardingDomainModule {

    @Provides
    fun providesObserveOnboardingCompletedUseCase(repository: OnboardingRepository): ObserveOnboardingCompletedUseCase =
        ObserveOnboardingCompletedUseCaseImpl(repository)

    @Provides
    fun providesCompleteOnboardingUseCase(repository: OnboardingRepository): CompleteOnboardingUseCase =
        CompleteOnboardingUseCaseImpl(repository)

    @Provides
    fun providesShouldOfferRestrictedSettingsHelpUseCase(
        repository: RestrictedSettingsRepository
    ): ShouldOfferRestrictedSettingsHelpUseCase = ShouldOfferRestrictedSettingsHelpUseCaseImpl(repository)
}
