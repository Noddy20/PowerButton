package com.feature.settings.presentation.settings

import androidx.lifecycle.viewModelScope
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.core.edition.AppEdition
import com.feature.settings.domain.usecase.ObserveHapticsEnabledUseCase
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import com.feature.settings.domain.usecase.SetHapticsEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val edition: AppEdition,
    observeShownActions: ObserveShownActionsUseCase,
    observeHapticsEnabled: ObserveHapticsEnabledUseCase,
    private val setHapticsEnabled: SetHapticsEnabledUseCase
) : BaseViewModel<SettingsState, SettingsEvent, SettingsEffect>() {

    init {
        // Not in createInitialState: BaseViewModel builds the initial state while it is itself
        // being constructed, before this class's constructor properties are set.
        setState { copy(hasShortcuts = edition.hasShortcuts) }
        viewModelScope.launch {
            observeShownActions().collect { actions -> setState { copy(shownActions = actions) } }
        }
        viewModelScope.launch {
            observeHapticsEnabled().collect { enabled -> setState { copy(isHapticsEnabled = enabled) } }
        }
    }

    override fun createInitialState() = SettingsState()

    override fun handleEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.HapticsToggled -> viewModelScope.launch { setHapticsEnabled(event.isOn) }

            // Not handled yet: the picker, the floating button and the system links come next.
            SettingsEvent.ActionsShownClicked,
            is SettingsEvent.FloatingButtonToggled,
            is SettingsEvent.StartOnBootToggled,
            SettingsEvent.BatteryFixClicked,
            SettingsEvent.SourceCodeClicked,
            SettingsEvent.PrivacyClicked -> Unit
        }
    }

    override fun handleEffect(effect: Effect) = Unit
}
