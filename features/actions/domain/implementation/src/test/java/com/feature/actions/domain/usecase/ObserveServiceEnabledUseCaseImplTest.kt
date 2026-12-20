package com.feature.actions.domain.usecase

import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.globalaction.GlobalActionOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveServiceEnabledUseCaseImplTest {
    @Test
    fun followsTheServiceConnection() = runTest {
        val connected = MutableStateFlow(false)
        val useCase = ObserveServiceEnabledUseCaseImpl(
            object : GlobalActionController {
                override val isServiceConnected = connected
                override fun perform(action: GlobalAction) = GlobalActionOutcome.DONE
            }
        )

        assertFalse(useCase().first())
        connected.value = true
        assertTrue(useCase().first())
    }
}
