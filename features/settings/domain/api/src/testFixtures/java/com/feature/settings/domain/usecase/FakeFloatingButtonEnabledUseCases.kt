package com.feature.settings.domain.usecase

import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [isEnabled]; off at first. */
class FakeObserveFloatingButtonEnabledUseCase(enabled: Boolean = false) : ObserveFloatingButtonEnabledUseCase {
    val isEnabled = MutableStateFlow(enabled)

    override fun invoke() = isEnabled
}

/** Records each value in [saved]. */
class FakeSetFloatingButtonEnabledUseCase : SetFloatingButtonEnabledUseCase {
    val saved = mutableListOf<Boolean>()

    override suspend fun invoke(enabled: Boolean) {
        saved += enabled
    }
}

/** Counts its calls in [calls]. */
class FakeShowHiddenFloatingButtonUseCase : ShowHiddenFloatingButtonUseCase {
    var calls = 0
        private set

    override suspend fun invoke() {
        calls++
    }
}

/** Emits [isEnabled]; on at first. */
class FakeObserveStartOnBootUseCase(enabled: Boolean = true) : ObserveStartOnBootUseCase {
    val isEnabled = MutableStateFlow(enabled)

    override fun invoke() = isEnabled
}

/** Records each value in [saved]. */
class FakeSetStartOnBootUseCase : SetStartOnBootUseCase {
    val saved = mutableListOf<Boolean>()

    override suspend fun invoke(enabled: Boolean) {
        saved += enabled
    }
}
