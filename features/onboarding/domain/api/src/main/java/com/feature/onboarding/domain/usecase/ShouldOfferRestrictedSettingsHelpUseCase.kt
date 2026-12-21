package com.feature.onboarding.domain.usecase

/** Whether to offer help with Android 13+ "restricted settings" on the Accessibility disclosure. */
interface ShouldOfferRestrictedSettingsHelpUseCase {
    operator fun invoke(): Boolean
}
