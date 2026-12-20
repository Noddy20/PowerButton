package com.feature.actions.domain.usecase

import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [isEnabled], which starts off. */
class FakeObserveServiceEnabledUseCase : ObserveServiceEnabledUseCase {
    val isEnabled = MutableStateFlow(false)

    override fun invoke() = isEnabled
}
