package com.feature.onboarding.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Start of onboarding: Welcome (01), then the Accessibility disclosure (02). */
@Serializable
data object OnboardingRoute : NavKey
