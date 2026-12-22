package com.feature.settings.data.repository

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow

internal class ActionsShownRepositoryImpl(private val preference: Preference) : ActionsShownRepository {

    override val shownActionNames: Flow<Set<String>> = preference.getValueFlow(KEY, emptySet())

    override suspend fun setShownActionNames(names: Set<String>) {
        preference.setValue(KEY, names)
    }

    private companion object {
        val KEY = PreferencesKey.StringSetKey("actions_shown")
    }
}
