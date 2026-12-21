package com.feature.onboarding.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The Accessibility disclosure (02). Only Welcome opens it, so the key stays in this module. */
@Serializable
internal data object AccessibilityDisclosureKey : NavKey
