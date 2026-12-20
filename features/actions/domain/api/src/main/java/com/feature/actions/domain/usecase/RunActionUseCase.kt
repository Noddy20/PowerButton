package com.feature.actions.domain.usecase

import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult

/** Runs an action from any entry point: the app, the floating button, a tile or the widget. */
interface RunActionUseCase {
    suspend operator fun invoke(action: Action): ActionResult
}
