package com.feature.onboarding.presentation.disclosure

import androidx.lifecycle.viewModelScope
import com.core.analytics.Analytics
import com.core.analytics.AnalyticsEvent
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import com.feature.onboarding.domain.usecase.ObserveOnboardingCompletedUseCase
import com.feature.onboarding.domain.usecase.ShouldOfferRestrictedSettingsHelpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The Accessibility disclosure. "Agree and continue" is the explicit consent Play requires, and
 * only then are the system settings opened. After that, onboarding completes as soon as the service connects,
 * which also covers the user coming back from settings, or with "Not now". The service is only
 * watched after consent, so a service that is already on never skips the disclosure. Home's
 * service-off sheet leads back here later.
 *
 * Where Android 13+ may block the service as a restricted setting, coming back from the
 * settings without the service on opens the help sheet once; "Can't turn it on?" reopens it.
 */
@HiltViewModel
internal class AccessibilityDisclosureViewModel @Inject constructor(
    private val observeServiceEnabled: ObserveServiceEnabledUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val shouldOfferRestrictedSettingsHelp: ShouldOfferRestrictedSettingsHelpUseCase,
    private val observeOnboardingCompleted: ObserveOnboardingCompletedUseCase,
    private val analytics: Analytics
) : BaseViewModel<AccessibilityDisclosureState, AccessibilityDisclosureEvent, AccessibilityDisclosureEffect>() {

    private var isFinished = false
    private var serviceWatch: Job? = null
    private var isInSystemSettings = false
    private var hasShownHelpOnReturn = false

    init {
        // Not in createInitialState: BaseViewModel builds the initial state while it is itself
        // being constructed, before this class's constructor properties are set.
        setState { copy(offersRestrictedSettingsHelp = shouldOfferRestrictedSettingsHelp()) }
    }

    override fun createInitialState() = AccessibilityDisclosureState()

    override fun handleEvent(event: AccessibilityDisclosureEvent) {
        when (event) {
            AccessibilityDisclosureEvent.AgreeClicked -> {
                setState { copy(hasAgreed = true) }
                viewModelScope.launch {
                    if (isOnboarding()) analytics.log(AnalyticsEvent.OnboardingStepCompleted(STEP_DISCLOSURE))
                }
                isInSystemSettings = true
                dispatchEffect { AccessibilityDisclosureEffect.OpenAccessibilitySettings }
                watchServiceAfterConsent()
            }

            AccessibilityDisclosureEvent.NotNowClicked -> viewModelScope.launch {
                analytics.log(AnalyticsEvent.PermissionDenied(PERMISSION_ACCESSIBILITY))
                finish()
            }

            AccessibilityDisclosureEvent.Resumed -> onResumed()

            AccessibilityDisclosureEvent.RestrictedSettingsHelpClicked ->
                setState { copy(isRestrictedSettingsHelpShown = true) }

            AccessibilityDisclosureEvent.RestrictedSettingsHelpDismissed ->
                setState { copy(isRestrictedSettingsHelpShown = false) }

            AccessibilityDisclosureEvent.OpenAppInfoClicked -> {
                setState { copy(isRestrictedSettingsHelpShown = false) }
                isInSystemSettings = true
                dispatchEffect { AccessibilityDisclosureEffect.OpenAppInfo }
            }
        }
    }

    override fun handleEffect(effect: Effect) = Unit

    private fun onResumed() {
        if (!isInSystemSettings) return
        isInSystemSettings = false
        // A connected service finishes onboarding instead; this is a return without it.
        if (isFinished || !currentState.offersRestrictedSettingsHelp || hasShownHelpOnReturn) return
        hasShownHelpOnReturn = true
        setState { copy(isRestrictedSettingsHelpShown = true) }
    }

    private fun watchServiceAfterConsent() {
        if (serviceWatch != null) return
        serviceWatch = viewModelScope.launch {
            observeServiceEnabled().first { it }
            analytics.log(AnalyticsEvent.PermissionGranted(PERMISSION_ACCESSIBILITY))
            finish()
        }
    }

    private suspend fun finish() {
        if (isFinished) return
        isFinished = true
        // The disclosure also opens from Home; only the first run through it is onboarding.
        if (isOnboarding()) analytics.log(AnalyticsEvent.OnboardingCompleted)
        completeOnboarding()
        dispatchEffect { AccessibilityDisclosureEffect.Finished }
    }

    private suspend fun isOnboarding() = !observeOnboardingCompleted().first()

    private companion object {
        const val STEP_DISCLOSURE = "disclosure"
        const val PERMISSION_ACCESSIBILITY = "accessibility_service"
    }
}
