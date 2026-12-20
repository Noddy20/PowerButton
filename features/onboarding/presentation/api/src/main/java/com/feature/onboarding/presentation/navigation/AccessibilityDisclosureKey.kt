package com.feature.onboarding.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * The Accessibility disclosure (02) on its own: Welcome opens it during onboarding, and Home opens
 * it when an action needs the service while it's off. It returns to Home when it finishes.
 */
@Serializable
data object AccessibilityDisclosureKey : NavKey
