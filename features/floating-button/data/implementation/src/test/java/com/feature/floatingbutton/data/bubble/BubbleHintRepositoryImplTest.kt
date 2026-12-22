package com.feature.floatingbutton.data.bubble

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleHintRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = BubbleHintRepositoryImpl(preference)

    @Test
    fun theHintIsNotShownAtFirst() = runTest {
        assertFalse(repository.isHintShown.first())
    }

    @Test
    fun setHintShownIsStoredUnderBubbleHintShown() = runTest {
        repository.setHintShown()

        assertTrue(repository.isHintShown.first())
        assertEquals(mapOf("bubble_hint_shown" to true), preference.values.value)
    }
}
