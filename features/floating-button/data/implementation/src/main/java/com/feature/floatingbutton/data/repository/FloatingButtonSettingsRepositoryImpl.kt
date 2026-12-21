package com.feature.floatingbutton.data.repository

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow

internal class FloatingButtonSettingsRepositoryImpl(private val preference: Preference) :
    FloatingButtonSettingsRepository {

    override val isEnabled: Flow<Boolean> = preference.getValueFlow(KEY, false)

    override suspend fun setEnabled(enabled: Boolean) {
        preference.setValue(KEY, enabled)
    }

    private companion object {
        val KEY = PreferencesKey.BooleanKey("floating_enabled")
    }
}
