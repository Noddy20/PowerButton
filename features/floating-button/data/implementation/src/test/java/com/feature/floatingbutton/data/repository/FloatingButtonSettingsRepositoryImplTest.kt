package com.feature.floatingbutton.data.repository

import com.core.storage.preference.FakePreference
import com.core.storage.preference.PreferencesKey
import com.feature.floatingbutton.data.bubble.BubbleSize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingButtonSettingsRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = FloatingButtonSettingsRepositoryImpl(preference)

    @Test
    fun isOffAtFirst() = runTest {
        assertFalse(repository.isEnabled.first())
    }

    @Test
    fun setEnabledIsStoredUnderFloatingEnabled() = runTest {
        repository.setEnabled(true)

        assertTrue(repository.isEnabled.first())
        assertEquals(mapOf("floating_enabled" to true), preference.values.value)
    }

    @Test
    fun theBubbleIsHiddenUnderBubbleHidden() = runTest {
        assertFalse(repository.isBubbleHidden.first())

        repository.setBubbleHidden(true)

        assertTrue(repository.isBubbleHidden.first())
        assertEquals(true, preference.values.value["bubble_hidden"])
    }

    @Test
    fun aSizeThisVersionDoesntKnowReadsAsMedium() = runTest {
        preference.setValue(PreferencesKey.StringKey("bubble_size"), "HUGE")

        assertEquals(BubbleSize.MEDIUM, repository.bubbleSize.first())
    }

    @Test
    fun theSizeIsMediumUntilPickedAndStoredByName() = runTest {
        assertEquals(BubbleSize.MEDIUM, repository.bubbleSize.first())

        repository.setBubbleSize(BubbleSize.LARGE)

        assertEquals(BubbleSize.LARGE, repository.bubbleSize.first())
        assertEquals("LARGE", preference.values.value["bubble_size"])
    }

    @Test
    fun startOnBootIsOnUntilTurnedOff() = runTest {
        assertTrue(repository.isStartOnBoot.first())

        repository.setStartOnBoot(false)

        assertFalse(repository.isStartOnBoot.first())
        assertEquals(false, preference.values.value["start_on_boot"])
    }
}
