package com.core.analytics

import kotlinx.coroutines.flow.MutableStateFlow

/** Holds the consent in memory; set [hasToggle] for a build where the user decides in the app. */
class FakeAnalyticsConsent(override val hasToggle: Boolean = true) : AnalyticsConsent {
    override val isGranted = MutableStateFlow(false)
    override val isOptInPending = MutableStateFlow(false)

    override suspend fun setGranted(granted: Boolean) {
        isGranted.value = granted
        isOptInPending.value = false
    }

    override fun onAdConsent(allowsAnalytics: Boolean) {
        isGranted.value = allowsAnalytics
    }
}
