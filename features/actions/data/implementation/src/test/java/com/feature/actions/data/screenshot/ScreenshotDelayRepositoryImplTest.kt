package com.feature.actions.data.screenshot

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenshotDelayRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = ScreenshotDelayRepositoryImpl(preference)

    @Test
    fun isZeroByDefault() = runTest {
        assertEquals(0, repository.delaySeconds.first())
    }

    @Test
    fun theDelayIsStoredUnderScreenshotDelaySeconds() = runTest {
        repository.setDelaySeconds(5)

        assertEquals(5, repository.delaySeconds.first())
        assertEquals(mapOf("screenshot_delay_seconds" to 5), preference.values.value)
    }
}
