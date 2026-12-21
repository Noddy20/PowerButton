package com.feature.home.presentation.home

import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel
import com.feature.actions.domain.model.Action

/**
 * @property actions the action tiles, in grid order. All six until the Settings "Actions shown"
 * picker (T30, T32) filters them.
 * @property isServiceEnabled whether actions that need the Accessibility service can run.
 */
internal data class HomeState(val actions: List<Action> = Action.entries, val isServiceEnabled: Boolean = false) :
    ViewStateModel

internal sealed interface HomeEvent : Event {
    /** Running the action arrives with T26. */
    data class ActionClicked(val action: Action) : HomeEvent
}

internal sealed interface HomeEffect : Effect
