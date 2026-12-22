package com.feature.floatingbutton.data.repository

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import com.feature.floatingbutton.data.bubble.BubbleSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class FloatingButtonSettingsRepositoryImpl(private val preference: Preference) :
    FloatingButtonSettingsRepository {

    override val isEnabled: Flow<Boolean> = preference.getValueFlow(KEY, false)

    override val isBubbleHidden: Flow<Boolean> = preference.getValueFlow(HIDDEN_KEY, false)

    // A name this version doesn't know falls back to Medium.
    override val bubbleSize: Flow<BubbleSize> = preference.getValueFlow(SIZE_KEY, BubbleSize.MEDIUM.name)
        .map { name -> BubbleSize.entries.firstOrNull { it.name == name } ?: BubbleSize.MEDIUM }

    override val isStartOnBoot: Flow<Boolean> = preference.getValueFlow(BOOT_KEY, true)

    override suspend fun setEnabled(enabled: Boolean) {
        preference.setValue(KEY, enabled)
    }

    override suspend fun setBubbleHidden(hidden: Boolean) {
        preference.setValue(HIDDEN_KEY, hidden)
    }

    override suspend fun setBubbleSize(size: BubbleSize) {
        preference.setValue(SIZE_KEY, size.name)
    }

    override suspend fun setStartOnBoot(enabled: Boolean) {
        preference.setValue(BOOT_KEY, enabled)
    }

    private companion object {
        val KEY = PreferencesKey.BooleanKey("floating_enabled")
        val HIDDEN_KEY = PreferencesKey.BooleanKey("bubble_hidden")
        val SIZE_KEY = PreferencesKey.StringKey("bubble_size")
        val BOOT_KEY = PreferencesKey.BooleanKey("start_on_boot")
    }
}
