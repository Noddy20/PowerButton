package com.feature.actions.domain.haptics

import com.feature.actions.data.haptics.FakeHapticsSettingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HapticFeedbackImplTest {
    private val repository = FakeHapticsSettingRepository()

    @Test
    fun performsWhileTheSettingIsOnAndSkipsWhileItIsOff() = runTest {
        val haptics = HapticFeedbackImpl(repository, backgroundScope + UnconfinedTestDispatcher(testScheduler))
        var count = 0

        haptics.perform { count++ }
        repository.setEnabled(false)
        haptics.perform { count++ }
        repository.setEnabled(true)
        haptics.perform { count++ }

        assertEquals(2, count)
    }
}
