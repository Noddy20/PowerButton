package com.feature.settings.domain.usecase

import com.feature.actions.domain.model.ScreenshotDelay
import kotlinx.coroutines.flow.Flow

/** How long a screenshot waits after its button is tapped; off until the user picks. */
interface ObserveScreenshotDelayUseCase {
    operator fun invoke(): Flow<ScreenshotDelay>
}

interface SetScreenshotDelayUseCase {
    suspend operator fun invoke(delay: ScreenshotDelay)
}
