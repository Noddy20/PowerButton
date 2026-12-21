package com.feature.onboarding.presentation.disclosure

import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel

/**
 * [hasAgreed]: the user tapped "Agree and continue" at least once, so consent is given.
 * [offersRestrictedSettingsHelp]: Android 13+ may block the service for this install, so after
 * consent the screen offers "Can't turn it on?". [isRestrictedSettingsHelpShown]: its sheet is open.
 */
internal data class AccessibilityDisclosureState(
    val hasAgreed: Boolean = false,
    val offersRestrictedSettingsHelp: Boolean = false,
    val isRestrictedSettingsHelpShown: Boolean = false
) : ViewStateModel {
    val showsRestrictedSettingsHelpButton: Boolean
        get() = hasAgreed && offersRestrictedSettingsHelp
}

internal sealed interface AccessibilityDisclosureEvent : Event {
    data object AgreeClicked : AccessibilityDisclosureEvent

    data object NotNowClicked : AccessibilityDisclosureEvent

    /** The screen resumed, for example after the user came back from the system settings. */
    data object Resumed : AccessibilityDisclosureEvent

    data object RestrictedSettingsHelpClicked : AccessibilityDisclosureEvent

    data object RestrictedSettingsHelpDismissed : AccessibilityDisclosureEvent

    data object OpenAppInfoClicked : AccessibilityDisclosureEvent
}

internal sealed interface AccessibilityDisclosureEffect : Effect {
    data object OpenAccessibilitySettings : AccessibilityDisclosureEffect

    data object OpenAppInfo : AccessibilityDisclosureEffect

    /** Onboarding is complete: the service was turned on, or the user chose "Not now". */
    data object Finished : AccessibilityDisclosureEffect
}
