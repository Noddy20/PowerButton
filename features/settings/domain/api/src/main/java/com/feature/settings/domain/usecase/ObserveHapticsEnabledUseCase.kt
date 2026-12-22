package com.feature.settings.domain.usecase

import kotlinx.coroutines.flow.Flow

/** Whether taps give haptic feedback. On by default. */
interface ObserveHapticsEnabledUseCase {
    operator fun invoke(): Flow<Boolean>
}
