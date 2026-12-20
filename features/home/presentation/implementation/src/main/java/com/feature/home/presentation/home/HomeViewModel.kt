package com.feature.home.presentation.home

import androidx.lifecycle.viewModelScope
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.core.logger.Logger
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.RunActionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    observeServiceEnabled: ObserveServiceEnabledUseCase,
    private val runAction: RunActionUseCase
) : BaseViewModel<HomeState, HomeEvent, HomeEffect>() {

    init {
        viewModelScope.launch {
            observeServiceEnabled().collect { enabled -> setState { copy(isServiceEnabled = enabled) } }
        }
    }

    override fun createInitialState() = HomeState()

    override fun handleEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.ActionClicked -> run(event.action)

            HomeEvent.TurnOnServiceClicked -> {
                setState { copy(isServiceOffSheetShown = false) }
                dispatchEffect { HomeEffect.OpenAccessibilityDisclosure }
            }

            HomeEvent.ServiceOffSheetDismissed -> setState { copy(isServiceOffSheetShown = false) }
        }
    }

    override fun handleEffect(effect: Effect) = Unit

    private fun run(action: Action) {
        viewModelScope.launch {
            when (val result = runAction(action)) {
                ActionResult.Done -> Unit

                ActionResult.ServiceDisabled -> setState { copy(isServiceOffSheetShown = true) }

                is ActionResult.Failed -> {
                    Logger.w("$action failed: ${result.reason}")
                    dispatchEffect { HomeEffect.ShowActionFailed(action) }
                }
            }
        }
    }
}
