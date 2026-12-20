package com.feature.actions.data.globalaction

import kotlinx.coroutines.flow.Flow

interface GlobalActionController {
    /** True while the PowerButton Accessibility service is connected. */
    val isServiceConnected: Flow<Boolean>

    fun perform(action: GlobalAction): GlobalActionOutcome
}
