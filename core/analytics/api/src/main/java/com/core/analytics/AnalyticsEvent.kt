package com.core.analytics

/**
 * Every event the app logs. Parameters never hold screen content, app names or personal data:
 * only the names of the app's own steps, permissions and actions.
 *
 * @property name the event's name, in snake_case as analytics tools expect.
 * @property params the event's parameters.
 */
sealed class AnalyticsEvent(val name: String, val params: Map<String, String> = emptyMap()) {
    data object OnboardingStarted : AnalyticsEvent("onboarding_started")

    /** @param step the onboarding step's name, such as `welcome` or `disclosure`. */
    data class OnboardingStepCompleted(val step: String) :
        AnalyticsEvent("onboarding_step_completed", mapOf("step" to step))

    data object OnboardingCompleted : AnalyticsEvent("onboarding_completed")

    /** @param type the permission's name, such as `accessibility_service`. */
    data class PermissionGranted(val type: String) : AnalyticsEvent("permission_granted", mapOf("type" to type))

    /** @param type the permission's name, such as `accessibility_service`. */
    data class PermissionDenied(val type: String) : AnalyticsEvent("permission_denied", mapOf("type" to type))

    /** @param action the action's name, such as `LOCK`. */
    data class ActionTapped(val action: String) : AnalyticsEvent("action_tapped", mapOf("action" to action))

    /**
     * @param action the action's name, such as `SCREENSHOT`.
     * @param reason why it failed, from the app's own failure reasons.
     */
    data class ActionFailed(val action: String, val reason: String) :
        AnalyticsEvent("action_failed", mapOf("action" to action, "reason" to reason))

    data object ProUpsellViewed : AnalyticsEvent("pro_upsell_viewed")

    data object ProUpsellClicked : AnalyticsEvent("pro_upsell_clicked")
}
