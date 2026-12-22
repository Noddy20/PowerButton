package com.feature.settings.data.repository

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [ActionsShownRepository] where the user hasn't picked yet. */
class FakeActionsShownRepository : ActionsShownRepository {
    override val shownActionNames = MutableStateFlow(emptySet<String>())

    override suspend fun setShownActionNames(names: Set<String>) {
        shownActionNames.value = names
    }
}
