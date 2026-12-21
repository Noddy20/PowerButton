package com.feature.home.presentation.home

import androidx.lifecycle.viewModelScope
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.viewmodel.BaseViewModel
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class HomeViewModel @Inject constructor(observeServiceEnabled: ObserveServiceEnabledUseCase) :
    BaseViewModel<HomeState, HomeEvent, HomeEffect>() {

    init {
        viewModelScope.launch {
            observeServiceEnabled().collect { enabled -> setState { copy(isServiceEnabled = enabled) } }
        }
    }

    override fun createInitialState() = HomeState()

    override fun handleEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.ActionClicked -> Unit
        }
    }

    override fun handleEffect(effect: Effect) = Unit
}
