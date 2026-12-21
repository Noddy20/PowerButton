package com.feature.settings.presentation.settings

import com.core.edition.AppEdition
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.model.Action
import com.feature.settings.domain.usecase.FakeObserveHapticsEnabledUseCase
import com.feature.settings.domain.usecase.FakeObserveShownActionsUseCase
import com.feature.settings.domain.usecase.FakeSetHapticsEnabledUseCase
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest : BaseCoroutineUnitTest() {
    private val shownActions = FakeObserveShownActionsUseCase()
    private val hapticsEnabled = FakeObserveHapticsEnabledUseCase()
    private val setHapticsEnabled = FakeSetHapticsEnabledUseCase()

    private fun viewModel(hasShortcuts: Boolean = true) = SettingsViewModel(
        edition = edition(hasShortcuts),
        observeShownActions = shownActions,
        observeHapticsEnabled = hapticsEnabled,
        setHapticsEnabled = setHapticsEnabled
    )

    @Test
    fun followsTheShownActions() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertEquals(Action.entries, viewModel.currentState.shownActions)

        shownActions.shown.value = listOf(Action.LOCK)
        runCurrent()

        assertEquals(listOf(Action.LOCK), viewModel.currentState.shownActions)
    }

    @Test
    fun theFloatingButtonSectionFollowsTheEdition() = runTest(mainCoroutineRule.testDispatcher) {
        assertTrue(viewModel(hasShortcuts = true).currentState.hasShortcuts)
        assertFalse(viewModel(hasShortcuts = false).currentState.hasShortcuts)
    }

    @Test
    fun theHapticsSwitchSavesAndFollowsTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertTrue(viewModel.currentState.isHapticsEnabled)

        viewModel.dispatchEvent(SettingsEvent.HapticsToggled(false))
        runCurrent()
        assertEquals(listOf(false), setHapticsEnabled.saved)

        hapticsEnabled.isEnabled.value = false
        runCurrent()
        assertFalse(viewModel.currentState.isHapticsEnabled)
    }

    private fun edition(hasShortcuts: Boolean) = AppEdition(
        editionName = "PowerButton",
        showsAds = !hasShortcuts,
        hasShortcuts = hasShortcuts,
        proStoreUri = null
    )
}
