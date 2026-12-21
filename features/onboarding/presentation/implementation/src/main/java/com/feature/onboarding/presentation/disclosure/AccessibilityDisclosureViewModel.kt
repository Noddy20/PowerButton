package com.feature.onboarding.presentation.disclosure

import androidx.lifecycle.viewModelScope
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Onboarding 02. "Agree and continue" is the explicit consent Play requires, and only then are
 * the system settings opened. After that, onboarding completes as soon as the service connects,
 * which also covers the user coming back from settings, or with "Not now". The service is only
 * watched after consent, so a service that is already on never skips the disclosure. Home's
 * service-off sheet leads back here later.
 */
@HiltViewModel
internal class AccessibilityDisclosureViewModel @Inject constructor(
    private val observeServiceEnabled: ObserveServiceEnabledUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase
) : BaseViewModel<AccessibilityDisclosureState, AccessibilityDisclosureEvent, AccessibilityDisclosureEffect>() {

    private var isFinished = false
    private var serviceWatch: Job? = null

    override fun createInitialState() = AccessibilityDisclosureState()

    override fun handleEvent(event: AccessibilityDisclosureEvent) {
        when (event) {
            AccessibilityDisclosureEvent.AgreeClicked -> {
                setState { copy(hasAgreed = true) }
                dispatchEffect { AccessibilityDisclosureEffect.OpenAccessibilitySettings }
                watchServiceAfterConsent()
            }

            AccessibilityDisclosureEvent.NotNowClicked -> viewModelScope.launch { finish() }
        }
    }

    override fun handleEffect(effect: Effect) = Unit

    private fun watchServiceAfterConsent() {
        if (serviceWatch != null) return
        serviceWatch = viewModelScope.launch {
            observeServiceEnabled().first { it }
            finish()
        }
    }

    private suspend fun finish() {
        if (isFinished) return
        isFinished = true
        completeOnboarding()
        dispatchEffect { AccessibilityDisclosureEffect.Finished }
    }
}
