package com.feature.actions.domain.usecase

import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult

/** Records each action in [actions] and answers with [result]. */
class FakeRunActionUseCase(var result: (Action) -> ActionResult = { ActionResult.Done }) : RunActionUseCase {
    private val _actions = mutableListOf<Action>()
    val actions: List<Action> get() = _actions

    override suspend fun invoke(action: Action): ActionResult {
        _actions += action
        return result(action)
    }
}
