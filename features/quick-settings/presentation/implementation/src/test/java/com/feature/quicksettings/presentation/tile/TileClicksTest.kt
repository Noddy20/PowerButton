package com.feature.quicksettings.presentation.tile

import com.feature.actions.domain.model.Action
import com.feature.actions.domain.usecase.FakeRunActionUseCase
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TileClicksTest {
    @Test
    fun aTapRunsTheTilesAction() = runTest {
        val runAction = FakeRunActionUseCase()
        val clicks = TileClicks(runAction, backgroundScope)

        clicks.onClick(Action.LOCK)
        runCurrent()

        assertEquals(listOf(Action.LOCK), runAction.actions)
    }
}
