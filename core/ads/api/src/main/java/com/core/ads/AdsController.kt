package com.core.ads

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.StateFlow

/**
 * Ads in the free Play build, with the consent they need. The other builds bind one that shows
 * nothing and never asks, so screens call it the same way in every build and never check the
 * edition themselves.
 */
interface AdsController {
    /**
     * Whether the user's region lets them change their ad consent later, so Settings offers
     * "Privacy options". False until consent has been checked.
     */
    val isPrivacyOptionsRequired: StateFlow<Boolean>

    /**
     * Checks the user's consent and, when the law needs it and none is stored, shows the consent
     * form over [activity]. Ads start only once they may be requested. Call it on every launch.
     */
    fun gatherConsent(activity: Activity)

    /** Shows the consent form again over [activity], so the user can change their choice. */
    fun showPrivacyOptions(activity: Activity)

    /** The banner slot under the top app bar. Empty, taking no space, when there's no ad. */
    @Composable
    fun Banner(modifier: Modifier)
}
