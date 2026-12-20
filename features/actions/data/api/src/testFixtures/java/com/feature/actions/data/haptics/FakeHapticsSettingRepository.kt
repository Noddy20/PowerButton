package com.feature.actions.data.haptics

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [HapticsSettingRepository], on by default like the real one. */
class FakeHapticsSettingRepository : HapticsSettingRepository {
    override val isEnabled = MutableStateFlow(true)

    override suspend fun setEnabled(enabled: Boolean) {
        isEnabled.value = enabled
    }
}
