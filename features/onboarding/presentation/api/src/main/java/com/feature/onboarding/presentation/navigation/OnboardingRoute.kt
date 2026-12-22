package com.feature.onboarding.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Start of onboarding: Welcome, then the Accessibility disclosure. */
@Serializable
data object OnboardingRoute : NavKey
