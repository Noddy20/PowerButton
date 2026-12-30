package com.feature.settings.domain.usecase

import com.feature.actions.data.screenshot.ScreenshotDelayRepository
import com.feature.actions.domain.model.ScreenshotDelay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ObserveScreenshotDelayUseCaseImpl(private val repository: ScreenshotDelayRepository) :
    ObserveScreenshotDelayUseCase {

    override fun invoke(): Flow<ScreenshotDelay> = repository.delaySeconds.map(ScreenshotDelay::ofSeconds)
}

internal class SetScreenshotDelayUseCaseImpl(private val repository: ScreenshotDelayRepository) :
    SetScreenshotDelayUseCase {

    override suspend fun invoke(delay: ScreenshotDelay) = repository.setDelaySeconds(delay.seconds)
}
