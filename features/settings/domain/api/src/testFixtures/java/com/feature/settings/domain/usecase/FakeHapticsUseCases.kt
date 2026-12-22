package com.feature.settings.domain.usecase

import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [isEnabled]; on at first. */
class FakeObserveHapticsEnabledUseCase(enabled: Boolean = true) : ObserveHapticsEnabledUseCase {
    val isEnabled = MutableStateFlow(enabled)

    override fun invoke() = isEnabled
}

/** Records each value in [saved]. */
class FakeSetHapticsEnabledUseCase : SetHapticsEnabledUseCase {
    val saved = mutableListOf<Boolean>()

    override suspend fun invoke(enabled: Boolean) {
        saved += enabled
    }
}
