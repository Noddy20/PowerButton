package com.core.analytics

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * @param followsAdConsent true in the build with ads, where analytics follows the ad consent.
 * @param needsOptIn whether the user's region needs an opt-in; read once, when first needed.
 */
internal class AnalyticsConsentImpl(
    private val preference: Preference,
    private val followsAdConsent: Boolean,
    needsOptIn: () -> Boolean
) : AnalyticsConsent {
    private val isOptInRegion by lazy(needsOptIn)
    private val adConsent = MutableStateFlow(false)

    override val hasToggle: Boolean = !followsAdConsent

    override val isGranted: Flow<Boolean> = if (followsAdConsent) {
        adConsent
    } else {
        flow { emitAll(preference.getValueFlow(GRANTED, !isOptInRegion)) }
    }

    override val isOptInPending: Flow<Boolean> = if (followsAdConsent) {
        flowOf(false)
    } else {
        flow {
            if (isOptInRegion) emitAll(preference.getValueFlow(ASKED, false).map { asked -> !asked }) else emit(false)
        }
    }

    override suspend fun setGranted(granted: Boolean) {
        if (followsAdConsent) return
        preference.setValue(GRANTED, granted)
        preference.setValue(ASKED, true)
    }

    override fun onAdConsent(allowsAnalytics: Boolean) {
        if (followsAdConsent) adConsent.value = allowsAnalytics
    }

    private companion object {
        val GRANTED = PreferencesKey.BooleanKey("analytics_consent")
        val ASKED = PreferencesKey.BooleanKey("analytics_consent_asked")
    }
}
