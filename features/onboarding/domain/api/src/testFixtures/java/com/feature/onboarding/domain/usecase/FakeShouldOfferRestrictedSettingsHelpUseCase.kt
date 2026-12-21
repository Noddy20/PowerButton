package com.feature.onboarding.domain.usecase

/** Answers with [offer]. */
class FakeShouldOfferRestrictedSettingsHelpUseCase(var offer: Boolean = false) :
    ShouldOfferRestrictedSettingsHelpUseCase {
    override fun invoke() = offer
}
