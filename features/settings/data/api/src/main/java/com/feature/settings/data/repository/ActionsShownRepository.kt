package com.feature.settings.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * The names of the actions Home shows (`actions_shown`). Empty until the user picks, which means
 * every action is shown.
 */
interface ActionsShownRepository {
    val shownActionNames: Flow<Set<String>>

    suspend fun setShownActionNames(names: Set<String>)
}
