package com.feature.home.presentation.home

import com.core.ads.FakeInterstitialGate
import com.core.ads.Press
import com.core.analytics.AnalyticsEvent
import com.core.analytics.FakeAnalytics
import com.core.analytics.FakeAnalyticsConsent
import com.core.edition.AppEdition
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.haptics.FakeHapticFeedback
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import com.feature.actions.domain.usecase.FakeObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.FakeRunActionUseCase
import com.feature.settings.domain.usecase.FakeObserveFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.FakeObserveShownActionsUseCase
import com.feature.settings.domain.usecase.FakeSetFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.FakeShowHiddenFloatingButtonUseCase
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest : BaseCoroutineUnitTest() {
    private val serviceEnabled = FakeObserveServiceEnabledUseCase()
    private val runAction = FakeRunActionUseCase()
    private var runActionBuilt = 0
    private val shownActions = FakeObserveShownActionsUseCase()
    private val haptics = FakeHapticFeedback()
    private val floatingEnabled = FakeObserveFloatingButtonEnabledUseCase()
    private val setFloatingEnabled = FakeSetFloatingButtonEnabledUseCase()
    private val showHidden = FakeShowHiddenFloatingButtonUseCase()
    private val edition = AppEdition(
        editionName = "PowerButton Pro",
        showsAds = false,
        hasShortcuts = true,
        proStoreUri = null
    )

    private val interstitialGate = FakeInterstitialGate()
    private val analyticsConsent = FakeAnalyticsConsent()
    private val analytics = FakeAnalytics()

    private fun newViewModel(edition: AppEdition = this.edition) = HomeViewModel(
        edition = edition,
        observeServiceEnabled = serviceEnabled,
        observeShownActions = shownActions,
        observeFloatingButtonEnabled = floatingEnabled,
        setFloatingButtonEnabled = setFloatingEnabled,
        showHiddenFloatingButton = showHidden,
        hapticFeedback = haptics,
        runAction = {
            runActionBuilt++
            runAction
        },
        interstitialGate = interstitialGate,
        analyticsConsent = analyticsConsent,
        analytics = analytics
    )

    private fun TestScope.viewModelWithEffects(): Pair<HomeViewModel, List<HomeEffect>> {
        val viewModel =
            newViewModel()
        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        // backgroundScope work only runs on runCurrent(), not advanceUntilIdle().
        runCurrent()
        return viewModel to effects
    }

    @Test
    fun showsEveryActionInOrder() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel =
            newViewModel()
        runCurrent()

        assertEquals(Action.entries, viewModel.currentState.actions)
    }

    @Test
    fun followsTheServiceState() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel =
            newViewModel()
        runCurrent()
        assertFalse(viewModel.currentState.isServiceEnabled)

        serviceEnabled.isEnabled.value = true
        runCurrent()
        assertTrue(viewModel.currentState.isServiceEnabled)

        serviceEnabled.isEnabled.value = false
        runCurrent()
        assertFalse(viewModel.currentState.isServiceEnabled)
    }

    @Test
    fun theOptInCardShowsWhileUnansweredAndSavesTheAnswer() = runTest(mainCoroutineRule.testDispatcher) {
        analyticsConsent.isOptInPending.value = true
        val (viewModel, _) = viewModelWithEffects()
        runCurrent()
        assertTrue(viewModel.currentState.isAnalyticsOptInShown)

        viewModel.dispatchEvent(HomeEvent.AnalyticsOptInAnswered(allow = true))
        runCurrent()

        assertTrue(analyticsConsent.isGranted.value)
        assertFalse(viewModel.currentState.isAnalyticsOptInShown)
    }

    @Test
    fun theOptInCardHidesWhenDeclined() = runTest(mainCoroutineRule.testDispatcher) {
        analyticsConsent.isOptInPending.value = true
        val (viewModel, _) = viewModelWithEffects()
        runCurrent()

        viewModel.dispatchEvent(HomeEvent.AnalyticsOptInAnswered(allow = false))
        runCurrent()

        assertFalse(analyticsConsent.isGranted.value)
        assertFalse(viewModel.currentState.isAnalyticsOptInShown)
    }

    @Test
    fun theActionRunnerIsBuiltOnlyWhenATileIsTapped() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()
        runCurrent()
        assertEquals(0, runActionBuilt)

        viewModel.dispatchEvent(HomeEvent.ActionClicked(Action.LOCK))
        runCurrent()

        assertEquals(1, runActionBuilt)
    }

    @Test
    fun onlyATileTapHasATapHaptic() {
        assertTrue(HomeEvent.ActionClicked(Action.LOCK).hasTapHaptic)
        assertFalse(HomeEvent.SettingsClicked.hasTapHaptic)
        assertFalse(HomeEvent.AddTilesClicked.hasTapHaptic)
    }

    @Test
    fun actionsGoThroughTheInterstitialGateAsTheirKindOfPress() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        listOf(Action.LOCK, Action.MUTE, Action.SCREENSHOT).forEach {
            viewModel.dispatchEvent(HomeEvent.ActionClicked(it))
        }
        runCurrent()

        assertEquals(listOf(Press.ACTION, Press.VOLUME, Press.SCREENSHOT), interstitialGate.presses)
        assertEquals(listOf(Action.LOCK, Action.MUTE, Action.SCREENSHOT), runAction.actions)
    }

    @Test
    fun tappingATileRunsItsAction() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.ActionClicked(Action.VOLUME_UP))
        runCurrent()

        assertEquals(listOf(Action.VOLUME_UP), runAction.actions)
        assertFalse(viewModel.currentState.isServiceOffSheetShown)
        assertEquals(emptyList<HomeEffect>(), effects)
    }

    @Test
    fun anActionNeedingTheServiceWhileItIsOffOpensTheSheet() = runTest(mainCoroutineRule.testDispatcher) {
        runAction.result = { ActionResult.ServiceDisabled }
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.ActionClicked(Action.LOCK))
        runCurrent()
        assertTrue(viewModel.currentState.isServiceOffSheetShown)

        viewModel.dispatchEvent(HomeEvent.TurnOnServiceClicked)
        runCurrent()
        assertFalse(viewModel.currentState.isServiceOffSheetShown)
        assertEquals(listOf(HomeEffect.OpenAccessibilityDisclosure), effects)
    }

    @Test
    fun dismissingTheSheetClosesIt() = runTest(mainCoroutineRule.testDispatcher) {
        runAction.result = { ActionResult.ServiceDisabled }
        val (viewModel, effects) = viewModelWithEffects()
        viewModel.dispatchEvent(HomeEvent.ActionClicked(Action.SCREENSHOT))
        runCurrent()
        assertTrue(viewModel.currentState.isServiceOffSheetShown)

        viewModel.dispatchEvent(HomeEvent.ServiceOffSheetDismissed)
        runCurrent()

        assertFalse(viewModel.currentState.isServiceOffSheetShown)
        assertEquals(emptyList<HomeEffect>(), effects)
    }

    @Test
    fun aFailedActionIsReported() = runTest(mainCoroutineRule.testDispatcher) {
        runAction.result = { ActionResult.Failed("no audio service") }
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.ActionClicked(Action.MUTE))
        runCurrent()

        assertEquals(listOf(HomeEffect.ShowActionFailed(Action.MUTE)), effects)
        assertEquals(
            listOf(AnalyticsEvent.ActionTapped("MUTE"), AnalyticsEvent.ActionFailed("MUTE", "no audio service")),
            analytics.events
        )
    }

    @Test
    fun theTitleIsTheEditionName() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel =
            newViewModel()

        assertEquals("PowerButton Pro", viewModel.currentState.title)
        assertTrue(viewModel.currentState.hasShortcuts)
    }

    @Test
    fun theFreeBuildOpensTheProListing() = runTest(mainCoroutineRule.testDispatcher) {
        val free = AppEdition(
            editionName = "PowerButton",
            showsAds = true,
            hasShortcuts = false,
            proStoreUri = "market://details?id=com.nnk.powerbutton.pro"
        )
        val viewModel =
            newViewModel(free)
        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        runCurrent()
        assertEquals(free.proStoreUri, viewModel.currentState.proStoreUri)
        assertFalse(viewModel.currentState.hasShortcuts)

        viewModel.dispatchEvent(HomeEvent.GetProClicked)
        runCurrent()

        assertEquals(listOf(HomeEffect.OpenStore("market://details?id=com.nnk.powerbutton.pro")), effects)
    }

    @Test
    fun theUpsellLogsEachViewAndTheClick() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = newViewModel(edition.copy(proStoreUri = "market://details?id=pro"))

        viewModel.dispatchEvent(HomeEvent.Started)
        viewModel.dispatchEvent(HomeEvent.GetProClicked)
        runCurrent()

        assertEquals(listOf(AnalyticsEvent.ProUpsellViewed, AnalyticsEvent.ProUpsellClicked), analytics.events)
    }

    @Test
    fun proBuildsLogNoUpsell() = runTest(mainCoroutineRule.testDispatcher) {
        val viewModel = newViewModel(edition.copy(proStoreUri = null))

        viewModel.dispatchEvent(HomeEvent.Started)
        runCurrent()

        assertEquals(emptyList<AnalyticsEvent>(), analytics.events)
    }

    @Test
    fun proBuildsShowNoUpsell() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.GetProClicked)
        runCurrent()

        assertEquals(null, viewModel.currentState.proStoreUri)
        assertEquals(emptyList<HomeEffect>(), effects)
    }

    @Test
    fun addTilesAsksTheSystemAndReportsTheOutcome() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.AddTilesClicked)
        viewModel.dispatchEvent(HomeEvent.TileRequestEnded(TileRequestOutcome.ADDED))
        viewModel.dispatchEvent(HomeEvent.TileRequestEnded(TileRequestOutcome.ALREADY_ADDED))
        viewModel.dispatchEvent(HomeEvent.TileRequestEnded(TileRequestOutcome.DECLINED))
        runCurrent()

        assertEquals(
            listOf(HomeEffect.RequestAddTile, HomeEffect.ShowTileAdded, HomeEffect.ShowTileAlreadyAdded),
            effects
        )
        assertFalse(viewModel.currentState.isTilesHelpShown)
    }

    @Test
    fun whenTheSystemCantAddTheTileTheManualStepsOpen() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.TileRequestEnded(TileRequestOutcome.FAILED))
        runCurrent()
        assertTrue(viewModel.currentState.isTilesHelpShown)

        viewModel.dispatchEvent(HomeEvent.TilesHelpDismissed)
        runCurrent()
        assertFalse(viewModel.currentState.isTilesHelpShown)
    }

    @Test
    fun addWidgetAsksTheLauncherToPinIt() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.AddWidgetClicked)
        runCurrent()

        assertEquals(listOf<HomeEffect>(HomeEffect.RequestPinWidget), effects)
    }

    @Test
    fun whenTheLauncherCantPinTheManualStepsOpen() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.WidgetPinUnsupported)
        runCurrent()
        assertTrue(viewModel.currentState.isWidgetHelpShown)

        viewModel.dispatchEvent(HomeEvent.WidgetHelpDismissed)
        runCurrent()
        assertFalse(viewModel.currentState.isWidgetHelpShown)
    }

    @Test
    fun theFloatingButtonSwitchSavesAndFollowsTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        serviceEnabled.isEnabled.value = true
        val (viewModel, _) = viewModelWithEffects()
        assertFalse(viewModel.currentState.isFloatingButtonOn)

        viewModel.dispatchEvent(HomeEvent.FloatingButtonToggled(true))
        runCurrent()
        floatingEnabled.isEnabled.value = true
        runCurrent()

        assertEquals(listOf(true), setFloatingEnabled.saved)
        assertTrue(viewModel.currentState.isFloatingButtonOn)
        assertFalse(viewModel.currentState.isServiceOffSheetShown)
    }

    @Test
    fun turningTheFloatingButtonOnWithTheServiceOffAsksForTheService() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.FloatingButtonToggled(true))
        runCurrent()

        assertEquals(listOf(true), setFloatingEnabled.saved)
        assertTrue(viewModel.currentState.isServiceOffSheetShown)
    }

    @Test
    fun openingTheAppBringsBackAHiddenBubble() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.Started)
        runCurrent()

        assertEquals(1, showHidden.calls)
    }

    @Test
    fun theSettingsButtonOpensSettings() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(HomeEvent.SettingsClicked)
        runCurrent()

        assertEquals(listOf(HomeEffect.OpenSettings), effects)
    }

    @Test
    fun showsOnlyThePickedActions() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        shownActions.shown.value = listOf(Action.LOCK, Action.SCREENSHOT)
        runCurrent()

        assertEquals(listOf(Action.LOCK, Action.SCREENSHOT), viewModel.currentState.actions)
    }

    @Test
    fun tapHapticsFollowTheSetting() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()
        var vibrations = 0

        viewModel.performTapHaptic { vibrations++ }
        haptics.isEnabled = false
        viewModel.performTapHaptic { vibrations++ }

        assertEquals(1, vibrations)
    }
}
