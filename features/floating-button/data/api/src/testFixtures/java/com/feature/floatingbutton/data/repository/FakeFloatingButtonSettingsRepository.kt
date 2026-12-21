package com.feature.floatingbutton.data.repository

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [FloatingButtonSettingsRepository], off at first like the real one. */
class FakeFloatingButtonSettingsRepository : FloatingButtonSettingsRepository {
    override val isEnabled = MutableStateFlow(false)

    override suspend fun setEnabled(enabled: Boolean) {
        isEnabled.value = enabled
    }
}
