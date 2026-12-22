package com.feature.settings.data.repository

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionsShownRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = ActionsShownRepositoryImpl(preference)

    @Test
    fun nothingIsPickedAtFirst() = runTest {
        assertTrue(repository.shownActionNames.first().isEmpty())
    }

    @Test
    fun thePickIsStoredUnderActionsShown() = runTest {
        repository.setShownActionNames(setOf("LOCK", "MUTE"))

        assertEquals(setOf("LOCK", "MUTE"), repository.shownActionNames.first())
        assertEquals(mapOf("actions_shown" to setOf("LOCK", "MUTE")), preference.values.value)
    }
}
