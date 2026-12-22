package com.feature.floatingbutton.data.bubble

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow

internal class BubbleHintRepositoryImpl(private val preference: Preference) : BubbleHintRepository {

    override val isHintShown: Flow<Boolean> = preference.getValueFlow(KEY, false)

    override suspend fun setHintShown() {
        preference.setValue(KEY, true)
    }

    private companion object {
        val KEY = PreferencesKey.BooleanKey("bubble_hint_shown")
    }
}
