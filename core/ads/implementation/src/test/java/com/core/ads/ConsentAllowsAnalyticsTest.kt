package com.core.ads

import org.junit.Assert.assertEquals
import org.junit.Test

class ConsentAllowsAnalyticsTest {
    @Test
    fun withoutAdConsentThereIsNoAnalytics() {
        assertEquals(false, consentAllowsAnalytics(canRequestAds = false, gdprApplies = false, purposeConsents = null))
    }

    @Test
    fun outsideGdprAdConsentIsEnough() {
        assertEquals(true, consentAllowsAnalytics(canRequestAds = true, gdprApplies = false, purposeConsents = null))
    }

    @Test
    fun underGdprItFollowsPurposeOne() {
        assertEquals(true, consentAllowsAnalytics(canRequestAds = true, gdprApplies = true, purposeConsents = "1101"))
        assertEquals(false, consentAllowsAnalytics(canRequestAds = true, gdprApplies = true, purposeConsents = "0111"))
        assertEquals(false, consentAllowsAnalytics(canRequestAds = true, gdprApplies = true, purposeConsents = null))
    }
}
