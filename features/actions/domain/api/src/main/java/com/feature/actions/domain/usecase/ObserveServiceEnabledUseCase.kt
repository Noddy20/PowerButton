package com.feature.actions.domain.usecase

import kotlinx.coroutines.flow.Flow

/** Whether the PowerButton Accessibility service is turned on and connected. */
interface ObserveServiceEnabledUseCase {
    operator fun invoke(): Flow<Boolean>
}
