package com.feature.actions.data.haptics

import kotlinx.coroutines.flow.Flow

/** The haptic feedback setting (`haptics_enabled`, on by default). Settings changes it. */
interface HapticsSettingRepository {
    val isEnabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)
}
