package com.feature.settings.domain.usecase

import com.feature.actions.domain.model.Action
import com.feature.settings.data.repository.ActionsShownRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ObserveShownActionsUseCaseImpl(private val repository: ActionsShownRepository) :
    ObserveShownActionsUseCase {

    override fun invoke(): Flow<List<Action>> = repository.shownActionNames.map { names ->
        // Names of actions a later version removed are ignored; nothing picked means all.
        Action.entries.filter { it.name in names }.ifEmpty { Action.entries }
    }
}

internal class SetShownActionsUseCaseImpl(private val repository: ActionsShownRepository) : SetShownActionsUseCase {

    override suspend fun invoke(actions: Set<Action>): Boolean {
        if (actions.isEmpty()) return false
        repository.setShownActionNames(actions.mapTo(mutableSetOf()) { it.name })
        return true
    }
}
