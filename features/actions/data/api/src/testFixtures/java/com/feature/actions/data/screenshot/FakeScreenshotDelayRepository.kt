package com.feature.actions.data.screenshot

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [ScreenshotDelayRepository], 0 seconds by default like the real one. */
class FakeScreenshotDelayRepository : ScreenshotDelayRepository {
    override val delaySeconds = MutableStateFlow(0)

    override suspend fun setDelaySeconds(seconds: Int) {
        delaySeconds.value = seconds
    }
}
