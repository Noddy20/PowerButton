package com.feature.onboarding.presentation.disclosure

import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel

/** [hasAgreed]: the user tapped "Agree and continue" at least once, so consent is given. */
internal data class AccessibilityDisclosureState(val hasAgreed: Boolean = false) : ViewStateModel

internal sealed interface AccessibilityDisclosureEvent : Event {
    data object AgreeClicked : AccessibilityDisclosureEvent

    data object NotNowClicked : AccessibilityDisclosureEvent
}

internal sealed interface AccessibilityDisclosureEffect : Effect {
    data object OpenAccessibilitySettings : AccessibilityDisclosureEffect

    /** Onboarding is complete: the service was turned on, or the user chose "Not now". */
    data object Finished : AccessibilityDisclosureEffect
}
