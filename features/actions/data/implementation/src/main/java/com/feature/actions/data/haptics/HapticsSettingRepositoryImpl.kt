package com.feature.actions.data.haptics

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow

internal class HapticsSettingRepositoryImpl(private val preference: Preference) : HapticsSettingRepository {

    override val isEnabled: Flow<Boolean> = preference.getValueFlow(KEY, DEFAULT)

    override suspend fun setEnabled(enabled: Boolean) {
        preference.setValue(KEY, enabled)
    }

    private companion object {
        val KEY = PreferencesKey.BooleanKey("haptics_enabled")
        const val DEFAULT = true
    }
}
