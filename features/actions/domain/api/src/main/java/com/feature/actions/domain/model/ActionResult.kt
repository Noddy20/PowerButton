package com.feature.actions.domain.model

sealed interface ActionResult {
    data object Done : ActionResult

    /** An accessibility-backed action while the service is off. */
    data object ServiceDisabled : ActionResult

    data class Failed(val reason: String) : ActionResult
}
