package com.feature.onboarding.presentation.disclosure

import com.core.analytics.AnalyticsEvent
import com.core.analytics.FakeAnalytics
import com.core.testutils.base.BaseCoroutineUnitTest
import com.feature.actions.domain.usecase.FakeObserveServiceEnabledUseCase
import com.feature.onboarding.domain.usecase.FakeCompleteOnboardingUseCase
import com.feature.onboarding.domain.usecase.FakeObserveOnboardingCompletedUseCase
import com.feature.onboarding.domain.usecase.FakeShouldOfferRestrictedSettingsHelpUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccessibilityDisclosureViewModelTest : BaseCoroutineUnitTest() {
    private val serviceEnabled = FakeObserveServiceEnabledUseCase()
    private val completeOnboarding = FakeCompleteOnboardingUseCase()
    private val restrictedSettingsHelp = FakeShouldOfferRestrictedSettingsHelpUseCase()
    private val onboardingCompleted = FakeObserveOnboardingCompletedUseCase()
    private val analytics = FakeAnalytics()

    private fun TestScope.viewModelWithEffects():
        Pair<AccessibilityDisclosureViewModel, List<AccessibilityDisclosureEffect>> {
        val viewModel = AccessibilityDisclosureViewModel(
            serviceEnabled,
            completeOnboarding,
            restrictedSettingsHelp,
            onboardingCompleted,
            analytics
        )
        val effects = mutableListOf<AccessibilityDisclosureEffect>()
        backgroundScope.launch(mainCoroutineRule.testDispatcher) { viewModel.effect.toList(effects) }
        // effect has no replay, so start collecting before anything is emitted. The collector
        // runs in backgroundScope, which advanceUntilIdle skips, so the tests use runCurrent.
        runCurrent()
        return viewModel to effects
    }

    @Test
    fun agreeingRecordsConsentAndOpensTheSettings() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()
        assertFalse(viewModel.currentState.hasAgreed)

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        runCurrent()

        assertTrue(viewModel.currentState.hasAgreed)
        assertEquals(listOf(AccessibilityDisclosureEffect.OpenAccessibilitySettings), effects)
        assertEquals(0, completeOnboarding.calls)
    }

    @Test
    fun onboardingLogsTheStepThePermissionAndTheEnd() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        runCurrent()
        serviceEnabled.isEnabled.value = true
        runCurrent()

        assertEquals(
            listOf(
                AnalyticsEvent.OnboardingStepCompleted("disclosure"),
                AnalyticsEvent.PermissionGranted("accessibility_service"),
                AnalyticsEvent.OnboardingCompleted
            ),
            analytics.events
        )
    }

    @Test
    fun notNowLogsTheDenial() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.NotNowClicked)
        runCurrent()

        assertEquals(
            listOf(AnalyticsEvent.PermissionDenied("accessibility_service"), AnalyticsEvent.OnboardingCompleted),
            analytics.events
        )
    }

    @Test
    fun fromHomeOnlyThePermissionIsLogged() = runTest(mainCoroutineRule.testDispatcher) {
        onboardingCompleted.isCompleted.value = true
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        runCurrent()
        serviceEnabled.isEnabled.value = true
        runCurrent()

        assertEquals(listOf(AnalyticsEvent.PermissionGranted("accessibility_service")), analytics.events)
    }

    @Test
    fun turningTheServiceOnCompletesOnboarding() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        runCurrent()

        serviceEnabled.isEnabled.value = true
        runCurrent()

        assertEquals(1, completeOnboarding.calls)
        assertEquals(AccessibilityDisclosureEffect.Finished, effects.last())
    }

    @Test
    fun notNowCompletesOnboardingWithoutTheService() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.NotNowClicked)
        runCurrent()

        assertEquals(1, completeOnboarding.calls)
        assertEquals(listOf(AccessibilityDisclosureEffect.Finished), effects)
    }

    @Test
    fun finishesOnlyOnce() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, effects) = viewModelWithEffects()

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.NotNowClicked)
        runCurrent()
        serviceEnabled.isEnabled.value = true
        runCurrent()

        assertEquals(1, completeOnboarding.calls)
        assertEquals(listOf(AccessibilityDisclosureEffect.Finished), effects)
    }

    @Test
    fun comingBackWithoutTheServiceOpensTheRestrictedSettingsHelpOnce() = runTest(mainCoroutineRule.testDispatcher) {
        restrictedSettingsHelp.offer = true
        val (viewModel, _) = viewModelWithEffects()
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.Resumed)
        runCurrent()
        assertFalse("Resuming before consent shows nothing", viewModel.currentState.isRestrictedSettingsHelpShown)

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.Resumed)
        runCurrent()
        assertTrue(viewModel.currentState.showsRestrictedSettingsHelpButton)
        assertTrue(viewModel.currentState.isRestrictedSettingsHelpShown)

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.RestrictedSettingsHelpDismissed)
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.Resumed)
        runCurrent()
        assertFalse("It opens by itself only once", viewModel.currentState.isRestrictedSettingsHelpShown)

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.RestrictedSettingsHelpClicked)
        runCurrent()
        assertTrue(viewModel.currentState.isRestrictedSettingsHelpShown)
    }

    @Test
    fun installsThatAreNotRestrictedNeverOfferTheHelp() = runTest(mainCoroutineRule.testDispatcher) {
        val (viewModel, _) = viewModelWithEffects()

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.Resumed)
        runCurrent()

        assertFalse(viewModel.currentState.showsRestrictedSettingsHelpButton)
        assertFalse(viewModel.currentState.isRestrictedSettingsHelpShown)
    }

    @Test
    fun openAppInfoClosesTheSheetAndOpensAppInfo() = runTest(mainCoroutineRule.testDispatcher) {
        restrictedSettingsHelp.offer = true
        val (viewModel, effects) = viewModelWithEffects()
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.RestrictedSettingsHelpClicked)

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.OpenAppInfoClicked)
        runCurrent()

        assertFalse(viewModel.currentState.isRestrictedSettingsHelpShown)
        assertEquals(listOf(AccessibilityDisclosureEffect.OpenAppInfo), effects)
    }

    @Test
    fun aServiceThatIsAlreadyOnDoesNotSkipConsent() = runTest(mainCoroutineRule.testDispatcher) {
        serviceEnabled.isEnabled.value = true
        val (viewModel, effects) = viewModelWithEffects()
        runCurrent()

        assertEquals(0, completeOnboarding.calls)
        assertTrue(effects.isEmpty())

        viewModel.dispatchEvent(AccessibilityDisclosureEvent.AgreeClicked)
        runCurrent()

        assertEquals(1, completeOnboarding.calls)
        assertEquals(
            listOf(
                AccessibilityDisclosureEffect.OpenAccessibilitySettings,
                AccessibilityDisclosureEffect.Finished
            ),
            effects
        )
    }
}
