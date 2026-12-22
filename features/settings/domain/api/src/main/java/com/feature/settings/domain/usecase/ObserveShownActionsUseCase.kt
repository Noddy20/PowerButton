package com.feature.settings.domain.usecase

import com.feature.actions.domain.model.Action
import kotlinx.coroutines.flow.Flow

/** The actions Home and the floating button show, in [Action] order. Every action until the user picks. */
interface ObserveShownActionsUseCase {
    operator fun invoke(): Flow<List<Action>>
}
