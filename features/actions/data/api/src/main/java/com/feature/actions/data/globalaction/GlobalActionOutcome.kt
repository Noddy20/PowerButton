package com.feature.actions.data.globalaction

enum class GlobalActionOutcome {
    DONE,

    /** The Accessibility service is off, or not connected yet. */
    SERVICE_NOT_CONNECTED,

    /** The system refused the action. */
    FAILED
}
