package com.feature.settings.presentation.settings

import com.core.ads.FakeAdsController
import com.core.analytics.FakeAnalyticsConsent
import com.core.edition.AppEdition
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ScreenshotDelay
import com.feature.floatingbutton.data.bubble.BubbleSize
import com.feature.settings.domain.usecase.FakeObserveBubbleSizeUseCase
import com.feature.settings.domain.usecase.FakeObserveFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.FakeObserveHapticsEnabledUseCase
import com.feature.settings.domain.usecase.FakeObserveScreenshotDelayUseCase
import com.feature.settings.domain.usecase.FakeObserveShownActionsUseCase
import com.feature.settings.domain.usecase.FakeObserveStartOnBootUseCase
import com.feature.settings.domain.usecase.FakeSetBubbleSizeUseCase
import com.feature.settings.domain.usecase.FakeSetFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.FakeSetHapticsEnabledUseCase
import com.feature.settings.domain.usecase.FakeSetScreenshotDelayUseCase
import com.feature.settings.domain.usecase.FakeSetShownActionsUseCase
import com.feature.settings.domain.usecase.FakeSetStartOnBootUseCase
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest : BaseCoroutineUnitTest() {
    private val shownActions = FakeObserveShownActionsUseCase()
    private val hapticsEnabled = FakeObserveHapticsEnabledUseCase()
    private val setHapticsEnabled = FakeSetHapticsEnabledUseCase()
    private val setShownActions = FakeSetShownActionsUseCase()
    private val screenshotDelay = FakeObserveScreenshotDelayUseCase()
    private val setScreenshotDelay = FakeSetScreenshotDelayUseCase()
    private val floatingEnabled = FakeObserveFloatingButtonEnabledUseCase()
    private val setFloatingEnabled = FakeSetFloatingButtonEnabledUseCase()
    private val bubbleSize = FakeObserveBubbleSizeUseCase()
    private val setBubbleSize = FakeSetBubbleSizeUseCase()
    private val startOnBoot = FakeObserveStartOnBootUseCase()
    private val setStartOnBoot = FakeSetStartOnBootUseCase()
    private val adsController = FakeAdsController()
    private val analyticsConsent = FakeAnalyticsConsent()

    private fun viewModel(hasShortcuts: Boolean = true) = viewModel(edition(hasShortcuts))

    private fun viewModel(edition: AppEdition) = SettingsViewModel(
        edition = edition,
        observeShownActions = shownActions,
        observeHapticsEnabled = hapticsEnabled,
        setHapticsEnabled = setHapticsEnabled,
        setShownActions = setShownActions,
        observeScreenshotDelay = screenshotDelay,
        setScreenshotDelay = setScreenshotDelay,
        observeFloatingButtonEnabled = floatingEnabled,
        setFloatingButtonEnabled = setFloatingEnabled,
        observeBubbleSize = bubbleSize,
        setBubbleSize = setBubbleSize,
        observeStartOnBoot = startOnBoot,
        setStartOnBoot = setStartOnBoot,
        adsController = adsController,
        analyticsConsent = analyticsConsent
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
    fun theFloatingButtonSwitchSavesAndFollowsTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertFalse(viewModel.currentState.isFloatingButtonOn)

        viewModel.dispatchEvent(SettingsEvent.FloatingButtonToggled(true))
        runCurrent()
        floatingEnabled.isEnabled.value = true
        runCurrent()

        assertEquals(listOf(true), setFloatingEnabled.saved)
        assertTrue(viewModel.currentState.isFloatingButtonOn)
    }

    @Test
    fun pickingABubbleSizeSavesItAndClosesThePicker() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertEquals(BubbleSize.MEDIUM, viewModel.currentState.bubbleSize)

        viewModel.dispatchEvent(SettingsEvent.BubbleSizeClicked)
        runCurrent()
        assertTrue(viewModel.currentState.isBubbleSizePickerShown)

        viewModel.dispatchEvent(SettingsEvent.BubbleSizePicked(BubbleSize.LARGE))
        runCurrent()
        bubbleSize.size.value = BubbleSize.LARGE
        runCurrent()

        assertEquals(listOf(BubbleSize.LARGE), setBubbleSize.saved)
        assertFalse(viewModel.currentState.isBubbleSizePickerShown)
        assertEquals(BubbleSize.LARGE, viewModel.currentState.bubbleSize)
    }

    @Test
    fun pickingAScreenshotDelaySavesItAndClosesThePicker() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertEquals(ScreenshotDelay.OFF, viewModel.currentState.screenshotDelay)

        viewModel.dispatchEvent(SettingsEvent.ScreenshotDelayClicked)
        runCurrent()
        assertTrue(viewModel.currentState.isScreenshotDelayPickerShown)

        viewModel.dispatchEvent(SettingsEvent.ScreenshotDelayPicked(ScreenshotDelay.FIVE))
        runCurrent()
        screenshotDelay.delay.value = ScreenshotDelay.FIVE
        runCurrent()

        assertEquals(listOf(ScreenshotDelay.FIVE), setScreenshotDelay.saved)
        assertFalse(viewModel.currentState.isScreenshotDelayPickerShown)
        assertEquals(ScreenshotDelay.FIVE, viewModel.currentState.screenshotDelay)
    }

    @Test
    fun dismissingTheScreenshotDelayPickerSavesNothing() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        viewModel.dispatchEvent(SettingsEvent.ScreenshotDelayClicked)
        viewModel.dispatchEvent(SettingsEvent.ScreenshotDelayPickerDismissed)
        runCurrent()

        assertFalse(viewModel.currentState.isScreenshotDelayPickerShown)
        assertEquals(emptyList<ScreenshotDelay>(), setScreenshotDelay.saved)
    }

    @Test
    fun dismissingTheSizePickerSavesNothing() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        viewModel.dispatchEvent(SettingsEvent.BubbleSizeClicked)
        viewModel.dispatchEvent(SettingsEvent.BubbleSizePickerDismissed)
        runCurrent()

        assertFalse(viewModel.currentState.isBubbleSizePickerShown)
        assertEquals(emptyList<BubbleSize>(), setBubbleSize.saved)
    }

    @Test
    fun theStartOnBootSwitchSavesAndFollowsTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertTrue(viewModel.currentState.isStartOnBootOn)

        viewModel.dispatchEvent(SettingsEvent.StartOnBootToggled(false))
        runCurrent()
        startOnBoot.isEnabled.value = false
        runCurrent()

        assertEquals(listOf(false), setStartOnBoot.saved)
        assertFalse(viewModel.currentState.isStartOnBootOn)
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

    @Test
    fun thePickerOpensWithTheShownActionsAndSavesTheTickedOnes() = runTest(mainCoroutineRule.testDispatcher) {
        shownActions.shown.value = listOf(Action.LOCK, Action.MUTE)
        val viewModel = viewModel()
        runCurrent()

        viewModel.dispatchEvent(SettingsEvent.ActionsShownClicked)
        runCurrent()
        assertEquals(setOf(Action.LOCK, Action.MUTE), viewModel.currentState.actionsPickerSelection)

        viewModel.dispatchEvent(SettingsEvent.PickerActionToggled(Action.MUTE))
        viewModel.dispatchEvent(SettingsEvent.PickerActionToggled(Action.SCREENSHOT))
        viewModel.dispatchEvent(SettingsEvent.PickerSaved)
        runCurrent()

        assertEquals(listOf(setOf(Action.LOCK, Action.SCREENSHOT)), setShownActions.saved)
        assertNull(viewModel.currentState.actionsPickerSelection)
    }

    @Test
    fun anEmptyPickIsNotSaved() = runTest(mainCoroutineRule.testDispatcher) {
        shownActions.shown.value = listOf(Action.LOCK)
        val viewModel = viewModel()
        runCurrent()

        viewModel.dispatchEvent(SettingsEvent.ActionsShownClicked)
        viewModel.dispatchEvent(SettingsEvent.PickerActionToggled(Action.LOCK))
        viewModel.dispatchEvent(SettingsEvent.PickerSaved)
        runCurrent()

        assertTrue(setShownActions.saved.isEmpty())
        assertEquals(emptySet<Action>(), viewModel.currentState.actionsPickerSelection)
    }

    @Test
    fun dismissingThePickerChangesNothing() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()

        viewModel.dispatchEvent(SettingsEvent.ActionsShownClicked)
        viewModel.dispatchEvent(SettingsEvent.PickerActionToggled(Action.LOCK))
        viewModel.dispatchEvent(SettingsEvent.PickerDismissed)
        runCurrent()

        assertTrue(setShownActions.saved.isEmpty())
        assertNull(viewModel.currentState.actionsPickerSelection)
    }

    @Test
    fun fixOpensTheBatteryHelpAndItsChoicesOpenTheirPages() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        runCurrent()

        viewModel.dispatchEvent(SettingsEvent.BatteryFixClicked)
        runCurrent()
        assertTrue(viewModel.currentState.isBatteryHelpShown)

        viewModel.dispatchEvent(SettingsEvent.BatterySettingsClicked)
        runCurrent()
        assertFalse(viewModel.currentState.isBatteryHelpShown)

        viewModel.dispatchEvent(SettingsEvent.BatteryFixClicked)
        viewModel.dispatchEvent(SettingsEvent.BatteryStepsClicked)
        runCurrent()

        assertEquals(
            listOf(SettingsEffect.OpenBatteryOptimizationSettings, SettingsEffect.OpenManufacturerBatterySteps),
            effects
        )
    }

    @Test
    fun privacyOptionsShowWhenTheRegionNeedsThemAndOpenTheConsentForm() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        runCurrent()
        assertFalse(viewModel.currentState.isPrivacyOptionsShown)

        adsController.isPrivacyOptionsRequired.value = true
        runCurrent()
        assertTrue(viewModel.currentState.isPrivacyOptionsShown)

        viewModel.dispatchEvent(SettingsEvent.PrivacyOptionsClicked)
        runCurrent()
        assertEquals(listOf<SettingsEffect>(SettingsEffect.ShowPrivacyOptions), effects)
    }

    @Test
    fun theAnalyticsSwitchFollowsAndSavesTheConsent() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        runCurrent()
        assertTrue(viewModel.currentState.hasAnalyticsSwitch)
        assertFalse(viewModel.currentState.isAnalyticsOn)

        viewModel.dispatchEvent(SettingsEvent.AnalyticsToggled(isOn = true))
        runCurrent()

        assertTrue(analyticsConsent.isGranted.value)
        assertTrue(viewModel.currentState.isAnalyticsOn)

        viewModel.dispatchEvent(SettingsEvent.AnalyticsToggled(isOn = false))
        runCurrent()

        assertFalse(analyticsConsent.isGranted.value)
        assertFalse(viewModel.currentState.isAnalyticsOn)
    }

    @Test
    fun theAboutRowsOpenTheRepositoryAndThePrivacyPolicy() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel()
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        runCurrent()

        viewModel.dispatchEvent(SettingsEvent.SourceCodeClicked)
        viewModel.dispatchEvent(SettingsEvent.PrivacyClicked)
        runCurrent()

        assertEquals(
            listOf(
                SettingsEffect.OpenUrl("https://github.com/Noddy20/PowerButton"),
                SettingsEffect.OpenUrl("https://noddy20.github.io/PowerButton/privacy")
            ),
            effects
        )
    }

    @Test
    fun getProOpensTheProListingInTheFreeBuild() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = viewModel(hasShortcuts = false)
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        runCurrent()
        assertEquals(PRO_URI, viewModel.currentState.proStoreUri)

        viewModel.dispatchEvent(SettingsEvent.GetProClicked)
        runCurrent()

        assertEquals(listOf(SettingsEffect.OpenStore(PRO_URI)), effects)
    }

    private fun edition(hasShortcuts: Boolean) = AppEdition(
        editionName = "PowerButton",
        showsAds = !hasShortcuts,
        hasShortcuts = hasShortcuts,
        proStoreUri = if (hasShortcuts) null else PRO_URI
    )

    private companion object {
        const val PRO_URI = "market://details?id=com.nnk.powerbutton.pro"
    }
}
