package com.feature.settings.presentation.settings

import androidx.lifecycle.viewModelScope
import com.core.ads.AdsController
import com.core.analytics.AnalyticsConsent
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.core.edition.AppEdition
import com.feature.settings.domain.usecase.ObserveBubbleSizeUseCase
import com.feature.settings.domain.usecase.ObserveFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.ObserveHapticsEnabledUseCase
import com.feature.settings.domain.usecase.ObserveScreenshotDelayUseCase
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import com.feature.settings.domain.usecase.ObserveStartOnBootUseCase
import com.feature.settings.domain.usecase.SetBubbleSizeUseCase
import com.feature.settings.domain.usecase.SetFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.SetHapticsEnabledUseCase
import com.feature.settings.domain.usecase.SetScreenshotDelayUseCase
import com.feature.settings.domain.usecase.SetShownActionsUseCase
import com.feature.settings.domain.usecase.SetStartOnBootUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val edition: AppEdition,
    observeShownActions: ObserveShownActionsUseCase,
    observeHapticsEnabled: ObserveHapticsEnabledUseCase,
    private val setHapticsEnabled: SetHapticsEnabledUseCase,
    private val setShownActions: SetShownActionsUseCase,
    observeScreenshotDelay: ObserveScreenshotDelayUseCase,
    private val setScreenshotDelay: SetScreenshotDelayUseCase,
    observeFloatingButtonEnabled: ObserveFloatingButtonEnabledUseCase,
    private val setFloatingButtonEnabled: SetFloatingButtonEnabledUseCase,
    observeBubbleSize: ObserveBubbleSizeUseCase,
    private val setBubbleSize: SetBubbleSizeUseCase,
    observeStartOnBoot: ObserveStartOnBootUseCase,
    private val setStartOnBoot: SetStartOnBootUseCase,
    adsController: AdsController,
    private val analyticsConsent: AnalyticsConsent
) : BaseViewModel<SettingsState, SettingsEvent, SettingsEffect>() {

    init {
        // Not in createInitialState: BaseViewModel builds the initial state while it is itself
        // being constructed, before this class's constructor properties are set.
        setState {
            copy(
                hasShortcuts = edition.hasShortcuts,
                proStoreUri = edition.proStoreUri,
                hasAnalyticsSwitch = analyticsConsent.hasToggle
            )
        }
        viewModelScope.launch {
            observeShownActions().collect { actions -> setState { copy(shownActions = actions) } }
        }
        viewModelScope.launch {
            observeHapticsEnabled().collect { enabled -> setState { copy(isHapticsEnabled = enabled) } }
        }
        viewModelScope.launch {
            observeScreenshotDelay().collect { delay -> setState { copy(screenshotDelay = delay) } }
        }
        viewModelScope.launch {
            observeFloatingButtonEnabled().collect { on -> setState { copy(isFloatingButtonOn = on) } }
        }
        viewModelScope.launch {
            observeBubbleSize().collect { size -> setState { copy(bubbleSize = size) } }
        }
        viewModelScope.launch {
            observeStartOnBoot().collect { on -> setState { copy(isStartOnBootOn = on) } }
        }
        viewModelScope.launch {
            analyticsConsent.isGranted.collect { on -> setState { copy(isAnalyticsOn = on) } }
        }
        viewModelScope.launch {
            adsController.isPrivacyOptionsRequired.collect { shown -> setState { copy(isPrivacyOptionsShown = shown) } }
        }
    }

    override fun createInitialState() = SettingsState()

    override fun handleEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.HapticsToggled -> viewModelScope.launch { setHapticsEnabled(event.isOn) }

            SettingsEvent.ActionsShownClicked ->
                setState { copy(actionsPickerSelection = shownActions.toSet()) }

            is SettingsEvent.PickerActionToggled -> setState {
                val selection = actionsPickerSelection ?: return@setState this
                copy(
                    actionsPickerSelection = if (event.action in
                        selection
                    ) {
                        selection - event.action
                    } else {
                        selection + event.action
                    }
                )
            }

            SettingsEvent.PickerSaved -> savePicker()

            SettingsEvent.PickerDismissed -> setState { copy(actionsPickerSelection = null) }

            SettingsEvent.BatteryFixClicked -> setState { copy(isBatteryHelpShown = true) }

            SettingsEvent.BatterySettingsClicked -> {
                setState { copy(isBatteryHelpShown = false) }
                dispatchEffect { SettingsEffect.OpenBatteryOptimizationSettings }
            }

            SettingsEvent.BatteryStepsClicked -> {
                setState { copy(isBatteryHelpShown = false) }
                dispatchEffect { SettingsEffect.OpenManufacturerBatterySteps }
            }

            SettingsEvent.BatteryHelpDismissed -> setState { copy(isBatteryHelpShown = false) }

            SettingsEvent.GetProClicked -> currentState.proStoreUri?.let { uri ->
                dispatchEffect { SettingsEffect.OpenStore(uri) }
            }

            SettingsEvent.SourceCodeClicked -> dispatchEffect { SettingsEffect.OpenUrl(SOURCE_CODE_URL) }

            SettingsEvent.PrivacyClicked -> dispatchEffect { SettingsEffect.OpenUrl(PRIVACY_POLICY_URL) }

            SettingsEvent.PrivacyOptionsClicked -> dispatchEffect { SettingsEffect.ShowPrivacyOptions }

            is SettingsEvent.AnalyticsToggled -> viewModelScope.launch { analyticsConsent.setGranted(event.isOn) }

            is SettingsEvent.FloatingButtonToggled -> viewModelScope.launch { setFloatingButtonEnabled(event.isOn) }

            SettingsEvent.BubbleSizeClicked -> setState { copy(isBubbleSizePickerShown = true) }

            is SettingsEvent.BubbleSizePicked -> {
                setState { copy(isBubbleSizePickerShown = false) }
                viewModelScope.launch { setBubbleSize(event.size) }
            }

            SettingsEvent.BubbleSizePickerDismissed -> setState { copy(isBubbleSizePickerShown = false) }

            SettingsEvent.ScreenshotDelayClicked -> setState { copy(isScreenshotDelayPickerShown = true) }

            is SettingsEvent.ScreenshotDelayPicked -> {
                setState { copy(isScreenshotDelayPickerShown = false) }
                viewModelScope.launch { setScreenshotDelay(event.delay) }
            }

            SettingsEvent.ScreenshotDelayPickerDismissed -> setState { copy(isScreenshotDelayPickerShown = false) }

            is SettingsEvent.StartOnBootToggled -> viewModelScope.launch { setStartOnBoot(event.isOn) }
        }
    }

    override fun handleEffect(effect: Effect) = Unit

    private fun savePicker() {
        val selection = currentState.actionsPickerSelection ?: return
        viewModelScope.launch {
            // An empty pick is refused and keeps the picker open; the Save button is off then too.
            if (setShownActions(selection)) setState { copy(actionsPickerSelection = null) }
        }
    }
}
