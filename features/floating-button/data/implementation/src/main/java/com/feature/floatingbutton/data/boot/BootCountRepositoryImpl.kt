package com.feature.floatingbutton.data.boot

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.first

internal class BootCountRepositoryImpl(private val preference: Preference) : BootCountRepository {

    override suspend fun lastBootCount(): Int? = preference.getValueFlow(KEY, UNSET).first().takeIf { it != UNSET }

    override suspend fun setLastBootCount(count: Int) {
        preference.setValue(KEY, count)
    }

    private companion object {
        val KEY = PreferencesKey.IntKey("last_boot_count")

        // Boot counts start at 1, so this never clashes with a real one.
        const val UNSET = -1
    }
}
