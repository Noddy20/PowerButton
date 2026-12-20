package com.feature.actions.domain.haptics

import com.feature.actions.data.haptics.HapticsSettingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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

private operator fun kotlinx.coroutines.CoroutineScope.plus(
    context: kotlin.coroutines.CoroutineContext
): kotlinx.coroutines.CoroutineScope = kotlinx.coroutines.CoroutineScope(coroutineContext + context)

private class FakeHapticsSettingRepository : HapticsSettingRepository {
    override val isEnabled = MutableStateFlow(true)

    override suspend fun setEnabled(enabled: Boolean) {
        isEnabled.value = enabled
    }
}
