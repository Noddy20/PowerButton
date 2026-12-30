package com.feature.actions.data.screenshot

import kotlinx.coroutines.flow.Flow

/** The screenshot delay setting in seconds (`screenshot_delay_seconds`), 0 by default. Settings changes it. */
interface ScreenshotDelayRepository {
    val delaySeconds: Flow<Int>

    suspend fun setDelaySeconds(seconds: Int)
}
