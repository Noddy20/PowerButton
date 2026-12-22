package com.core.analytics

import kotlinx.coroutines.flow.Flow

/**
 * Whether usage and crash data may be collected.
 *
 * - **playFree** follows the ad consent the user gave through Google's consent form.
 * - **playPaid** has no ads, so it asks itself: in the EEA, the UK and Switzerland (or when the
 *   country is unknown) Home asks once and nothing is collected until the user allows it;
 *   elsewhere it's on. Settings has a switch in every region.
 * - **fdroid** collects nothing.
 */
interface AnalyticsConsent {
    /** Whether data may be collected now. */
    val isGranted: Flow<Boolean>

    /** True while the user's region needs an opt-in they haven't answered: Home shows the card. */
    val isOptInPending: Flow<Boolean>

    /** Whether the user decides in this app, which shows the Settings switch. */
    val hasToggle: Boolean

    /** The user's answer, from the opt-in card or the Settings switch. */
    suspend fun setGranted(granted: Boolean)

    /** The ad consent's verdict on analytics, in the build where analytics follows it. */
    fun onAdConsent(allowsAnalytics: Boolean)
}
