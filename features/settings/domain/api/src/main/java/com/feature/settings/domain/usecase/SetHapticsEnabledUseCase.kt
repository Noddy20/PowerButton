package com.feature.settings.domain.usecase

/** Turns haptic feedback on taps on or off. */
interface SetHapticsEnabledUseCase {
    suspend operator fun invoke(enabled: Boolean)
}
