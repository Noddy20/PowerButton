package com.feature.settings.domain.usecase

import com.feature.actions.data.haptics.HapticsSettingRepository
import kotlinx.coroutines.flow.Flow

internal class ObserveHapticsEnabledUseCaseImpl(private val repository: HapticsSettingRepository) :
    ObserveHapticsEnabledUseCase {

    override fun invoke(): Flow<Boolean> = repository.isEnabled
}

internal class SetHapticsEnabledUseCaseImpl(private val repository: HapticsSettingRepository) :
    SetHapticsEnabledUseCase {

    override suspend fun invoke(enabled: Boolean) = repository.setEnabled(enabled)
}
