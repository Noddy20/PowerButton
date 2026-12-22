package com.feature.floatingbutton.data.boot

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BootCountRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = BootCountRepositoryImpl(preference)

    @Test
    fun nothingIsSavedAtFirst() = runTest {
        assertNull(repository.lastBootCount())
    }

    @Test
    fun theCountIsStoredUnderLastBootCount() = runTest {
        repository.setLastBootCount(42)

        assertEquals(42, repository.lastBootCount())
        assertEquals(mapOf("last_boot_count" to 42), preference.values.value)
    }
}
