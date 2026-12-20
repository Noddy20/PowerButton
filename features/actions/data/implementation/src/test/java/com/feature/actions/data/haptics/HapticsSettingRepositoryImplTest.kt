package com.feature.actions.data.haptics

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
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
