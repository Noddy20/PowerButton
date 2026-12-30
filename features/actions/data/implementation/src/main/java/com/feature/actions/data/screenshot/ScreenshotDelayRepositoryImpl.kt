package com.feature.actions.data.screenshot

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow

internal class ScreenshotDelayRepositoryImpl(private val preference: Preference) : ScreenshotDelayRepository {

    override val delaySeconds: Flow<Int> = preference.getValueFlow(KEY, DEFAULT_SECONDS)

    override suspend fun setDelaySeconds(seconds: Int) {
        preference.setValue(KEY, seconds)
    }

    private companion object {
        val KEY = PreferencesKey.IntKey("screenshot_delay_seconds")
        const val DEFAULT_SECONDS = 0
    }
}
