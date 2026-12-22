package com.feature.home.presentation.home

import androidx.lifecycle.viewModelScope
import com.core.ads.InterstitialGate
import com.core.ads.Press
import com.core.analytics.Analytics
import com.core.analytics.AnalyticsConsent
import com.core.analytics.AnalyticsEvent
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.core.edition.AppEdition
import com.core.logger.Logger
import com.feature.actions.domain.haptics.HapticFeedback
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.settings.domain.usecase.ObserveFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import com.feature.settings.domain.usecase.SetFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.ShowHiddenFloatingButtonUseCase
import dagger.Lazy
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val edition: AppEdition,
    observeServiceEnabled: ObserveServiceEnabledUseCase,
    observeShownActions: ObserveShownActionsUseCase,
    observeFloatingButtonEnabled: ObserveFloatingButtonEnabledUseCase,
    private val setFloatingButtonEnabled: SetFloatingButtonEnabledUseCase,
    private val showHiddenFloatingButton: ShowHiddenFloatingButtonUseCase,
    private val hapticFeedback: HapticFeedback,
    // Lazy: only a tile tap needs it, so building it stays off Home's start.
    private val runAction: Lazy<RunActionUseCase>,
    private val interstitialGate: InterstitialGate,
    private val analyticsConsent: AnalyticsConsent,
    private val analytics: Analytics
) : BaseViewModel<HomeState, HomeEvent, HomeEffect>() {

    init {
        viewModelScope.launch {
            analyticsConsent.isOptInPending.collect { pending -> setState { copy(isAnalyticsOptInShown = pending) } }
        }
        setState {
            copy(
                title = edition.editionName,
                proStoreUri = edition.proStoreUri,
                hasShortcuts = edition.hasShortcuts
            )
        }
        viewModelScope.launch {
            observeServiceEnabled().collect { enabled -> setState { copy(isServiceEnabled = enabled) } }
        }
        viewModelScope.launch {
            observeShownActions().collect { actions -> setState { copy(actions = actions) } }
        }
        viewModelScope.launch {
            observeFloatingButtonEnabled().collect { on -> setState { copy(isFloatingButtonOn = on) } }
        }
    }

    // The title is set in init, not here: BaseViewModel builds the initial state while it is
    // itself being constructed, before this class's constructor properties are set.
    override fun createInitialState() = HomeState()

    override fun handleEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.ActionClicked -> run(event.action)

            HomeEvent.TurnOnServiceClicked -> {
                setState { copy(isServiceOffSheetShown = false) }
                dispatchEffect { HomeEffect.OpenAccessibilityDisclosure }
            }

            HomeEvent.ServiceOffSheetDismissed -> setState { copy(isServiceOffSheetShown = false) }

            HomeEvent.SettingsClicked -> dispatchEffect { HomeEffect.OpenSettings }

            // A bubble hidden with a long-press stays hidden until the app is opened.
            HomeEvent.Started -> {
                viewModelScope.launch { showHiddenFloatingButton() }
                if (currentState.proStoreUri != null) analytics.log(AnalyticsEvent.ProUpsellViewed)
            }

            HomeEvent.GetProClicked -> currentState.proStoreUri?.let { uri ->
                analytics.log(AnalyticsEvent.ProUpsellClicked)
                dispatchEffect { HomeEffect.OpenStore(uri) }
            }

            is HomeEvent.FloatingButtonToggled -> toggleFloatingButton(event.isOn)

            HomeEvent.AddTilesClicked -> dispatchEffect { HomeEffect.RequestAddTile }

            is HomeEvent.TileRequestEnded -> when (event.outcome) {
                TileRequestOutcome.ADDED -> dispatchEffect { HomeEffect.ShowTileAdded }
                TileRequestOutcome.ALREADY_ADDED -> dispatchEffect { HomeEffect.ShowTileAlreadyAdded }
                TileRequestOutcome.DECLINED -> Unit
                TileRequestOutcome.FAILED -> setState { copy(isTilesHelpShown = true) }
            }

            HomeEvent.TilesHelpDismissed -> setState { copy(isTilesHelpShown = false) }

            HomeEvent.AddWidgetClicked -> dispatchEffect { HomeEffect.RequestPinWidget }

            HomeEvent.WidgetPinUnsupported -> setState { copy(isWidgetHelpShown = true) }

            HomeEvent.WidgetHelpDismissed -> setState { copy(isWidgetHelpShown = false) }

            is HomeEvent.AnalyticsOptInAnswered -> viewModelScope.launch { analyticsConsent.setGranted(event.allow) }
        }
    }

    override fun handleEffect(effect: Effect) = Unit

    /**
     * Runs [haptic], the screen's own haptic call, when a tile is tapped and the haptic feedback
     * setting is on. It is called straight from the tap so the vibration isn't delayed. It confirms
     * the press, like a keyboard's, so it comes before the action's outcome, whatever that is.
     */
    fun performTapHaptic(haptic: () -> Unit) = hapticFeedback.perform(haptic)

    /** The bubble lives in the Accessibility service, so turning it on with the service off asks for the service. */
    private fun toggleFloatingButton(isOn: Boolean) {
        viewModelScope.launch { setFloatingButtonEnabled(isOn) }
        if (isOn && !currentState.isServiceEnabled) setState { copy(isServiceOffSheetShown = true) }
    }

    private fun run(action: Action) {
        analytics.log(AnalyticsEvent.ActionTapped(action.name))
        viewModelScope.launch {
            var result: ActionResult = ActionResult.Done
            // In the free build an interstitial may come first; the action runs once it's closed.
            interstitialGate.run(action.press) { result = runAction.get()(action) }
            when (val outcome = result) {
                ActionResult.Done -> Unit

                ActionResult.ServiceDisabled -> setState { copy(isServiceOffSheetShown = true) }

                is ActionResult.Failed -> {
                    Logger.w("$action failed: ${outcome.reason}")
                    analytics.log(AnalyticsEvent.ActionFailed(action.name, outcome.reason))
                    dispatchEffect { HomeEffect.ShowActionFailed(action) }
                }
            }
        }
    }
}

/** How the interstitial gate counts a press of this action. */
private val Action.press: Press
    get() = when (this) {
        Action.VOLUME_UP, Action.VOLUME_DOWN, Action.MUTE -> Press.VOLUME
        Action.SCREENSHOT -> Press.SCREENSHOT
        Action.LOCK, Action.POWER_MENU -> Press.ACTION
    }
