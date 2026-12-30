package com.feature.settings.domain.usecase

import com.feature.actions.domain.model.ScreenshotDelay
import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [delay]; off at first. */
class FakeObserveScreenshotDelayUseCase(initial: ScreenshotDelay = ScreenshotDelay.OFF) :
    ObserveScreenshotDelayUseCase {
    val delay = MutableStateFlow(initial)

    override fun invoke() = delay
}

/** Records each delay in [saved]. */
class FakeSetScreenshotDelayUseCase : SetScreenshotDelayUseCase {
    val saved = mutableListOf<ScreenshotDelay>()

    override suspend fun invoke(delay: ScreenshotDelay) {
        saved += delay
    }
}
