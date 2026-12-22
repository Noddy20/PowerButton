package com.feature.settings.domain.usecase

import com.feature.actions.domain.model.Action

/** Saves the actions Home shows. At least one must stay shown. */
interface SetShownActionsUseCase {
    /** Returns false, and changes nothing, when [actions] is empty. */
    suspend operator fun invoke(actions: Set<Action>): Boolean
}
