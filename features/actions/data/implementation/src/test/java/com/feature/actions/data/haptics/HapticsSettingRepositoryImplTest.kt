package com.feature.actions.data.haptics

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HapticsSettingRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = HapticsSettingRepositoryImpl(preference)

    @Test
    fun isOnByDefault() = runTest {
        assertTrue(repository.isEnabled.first())
    }

    @Test
    fun setEnabledIsStoredUnderHapticsEnabled() = runTest {
        repository.setEnabled(false)

        assertFalse(repository.isEnabled.first())
        assertEquals(mapOf("haptics_enabled" to false), preference.values.value)
    }
}

private class FakePreference : Preference {
    val values = MutableStateFlow<Map<String, Any?>>(emptyMap())

    @Suppress("UNCHECKED_CAST")
    override fun <T> getValueFlow(key: PreferencesKey<T>, defaultValue: T): Flow<T> =
        values.map { (it[key.name] as T?) ?: defaultValue }

    override fun <T> getValueBlocking(key: PreferencesKey<T>, defaultValue: T): T =
        runBlocking { getValueFlow(key, defaultValue).first() }

    override suspend fun <T> setValue(key: PreferencesKey<T>, value: T) {
        values.value += key.name to value
    }
}
