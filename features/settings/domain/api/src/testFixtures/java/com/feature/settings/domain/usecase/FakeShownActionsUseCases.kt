package com.feature.settings.domain.usecase

import com.feature.actions.domain.model.Action
import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [shown]; every action at first. */
class FakeObserveShownActionsUseCase(initial: List<Action> = Action.entries) : ObserveShownActionsUseCase {
    val shown = MutableStateFlow(initial)

    override fun invoke() = shown
}

/** Records each save in [saved], and refuses an empty set like the real one. */
class FakeSetShownActionsUseCase : SetShownActionsUseCase {
    val saved = mutableListOf<Set<Action>>()

    override suspend fun invoke(actions: Set<Action>): Boolean {
        if (actions.isEmpty()) return false
        saved += actions
        return true
    }
}
