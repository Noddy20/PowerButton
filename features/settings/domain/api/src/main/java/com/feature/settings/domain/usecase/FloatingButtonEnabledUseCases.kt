package com.feature.settings.domain.usecase

import kotlinx.coroutines.flow.Flow

/** Whether the floating button is switched on. Always off in builds without it. */
interface ObserveFloatingButtonEnabledUseCase {
    operator fun invoke(): Flow<Boolean>
}

/** Switches the floating button on or off; it shows while the Accessibility service is on. */
interface SetFloatingButtonEnabledUseCase {
    suspend operator fun invoke(enabled: Boolean)
}

/** Whether the floating button comes back after the phone restarts; on by default. */
interface ObserveStartOnBootUseCase {
    operator fun invoke(): Flow<Boolean>
}

interface SetStartOnBootUseCase {
    suspend operator fun invoke(enabled: Boolean)
}
