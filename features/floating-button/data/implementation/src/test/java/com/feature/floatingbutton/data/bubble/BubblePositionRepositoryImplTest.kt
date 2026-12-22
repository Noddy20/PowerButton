package com.feature.floatingbutton.data.bubble

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BubblePositionRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = BubblePositionRepositoryImpl(preference)

    @Test
    fun nothingIsSavedAtFirst() = runTest {
        assertNull(repository.position.first())
    }

    @Test
    fun thePositionIsStoredUnderBubbleXAndY() = runTest {
        repository.save(BubblePosition(x = 0, y = 640))

        assertEquals(BubblePosition(x = 0, y = 640), repository.position.first())
        assertEquals(mapOf("bubble_x" to 0, "bubble_y" to 640), preference.values.value)
    }
}
