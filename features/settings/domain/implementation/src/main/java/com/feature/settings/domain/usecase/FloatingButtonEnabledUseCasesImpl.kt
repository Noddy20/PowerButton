package com.feature.settings.domain.usecase

import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import kotlinx.coroutines.flow.Flow

internal class ObserveFloatingButtonEnabledUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    ObserveFloatingButtonEnabledUseCase {

    override fun invoke(): Flow<Boolean> = repository.isEnabled
}

internal class SetFloatingButtonEnabledUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    SetFloatingButtonEnabledUseCase {

    override suspend fun invoke(enabled: Boolean) = repository.setEnabled(enabled)
}

internal class ShowHiddenFloatingButtonUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    ShowHiddenFloatingButtonUseCase {

    override suspend fun invoke() = repository.setBubbleHidden(false)
}
