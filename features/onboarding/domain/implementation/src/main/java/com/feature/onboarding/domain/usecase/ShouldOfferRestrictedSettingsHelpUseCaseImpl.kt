package com.feature.onboarding.domain.usecase

import com.feature.onboarding.data.restricted.RestrictedSettingsRepository

internal class ShouldOfferRestrictedSettingsHelpUseCaseImpl(private val repository: RestrictedSettingsRepository) :
    ShouldOfferRestrictedSettingsHelpUseCase {
    override fun invoke() = repository.mayBlockAccessibility()
}
