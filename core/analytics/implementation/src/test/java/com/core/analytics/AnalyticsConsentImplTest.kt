package com.core.analytics

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsConsentImplTest {
    private val preference = FakePreference()

    private fun consent(followsAdConsent: Boolean = false, optInRegion: Boolean = true) =
        AnalyticsConsentImpl(preference, followsAdConsent) { optInRegion }

    @Test
    fun inAnOptInRegionNothingIsCollectedUntilTheUserAllows() = runTest {
        val consent = consent(optInRegion = true)
        assertFalse(consent.isGranted.first())
        assertTrue(consent.isOptInPending.first())

        consent.setGranted(true)

        assertTrue(consent.isGranted.first())
        assertFalse(consent.isOptInPending.first())
    }

    @Test
    fun noThanksAlsoAnswersTheCard() = runTest {
        val consent = consent(optInRegion = true)

        consent.setGranted(false)

        assertFalse(consent.isGranted.first())
        assertFalse(consent.isOptInPending.first())
    }

    @Test
    fun elsewhereItsOnWithoutAskingAndTheSwitchTurnsItOff() = runTest {
        val consent = consent(optInRegion = false)
        assertTrue(consent.isGranted.first())
        assertFalse(consent.isOptInPending.first())
        assertTrue(consent.hasToggle)

        consent.setGranted(false)

        assertFalse(consent.isGranted.first())
    }

    @Test
    fun withAdsItFollowsTheAdConsentOnly() = runTest {
        val consent = consent(followsAdConsent = true, optInRegion = false)
        assertFalse(consent.hasToggle)
        assertFalse(consent.isOptInPending.first())
        assertFalse(consent.isGranted.first())

        consent.onAdConsent(true)
        assertTrue(consent.isGranted.first())

        consent.setGranted(false)
        assertTrue(consent.isGranted.first())
    }

    @Test
    fun withoutAdsTheAdConsentIsIgnored() = runTest {
        val consent = consent(optInRegion = true)

        consent.onAdConsent(true)

        assertFalse(consent.isGranted.first())
    }
}
