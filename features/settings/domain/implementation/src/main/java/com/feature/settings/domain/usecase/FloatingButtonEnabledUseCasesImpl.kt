package com.feature.settings.domain.usecase

import com.feature.floatingbutton.data.bubble.BubbleSize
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

internal class ObserveBubbleSizeUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    ObserveBubbleSizeUseCase {

    override fun invoke(): Flow<BubbleSize> = repository.bubbleSize
}

internal class SetBubbleSizeUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    SetBubbleSizeUseCase {

    override suspend fun invoke(size: BubbleSize) = repository.setBubbleSize(size)
}

internal class ObserveStartOnBootUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    ObserveStartOnBootUseCase {

    override fun invoke(): Flow<Boolean> = repository.isStartOnBoot
}

internal class SetStartOnBootUseCaseImpl(private val repository: FloatingButtonSettingsRepository) :
    SetStartOnBootUseCase {

    override suspend fun invoke(enabled: Boolean) = repository.setStartOnBoot(enabled)
}
