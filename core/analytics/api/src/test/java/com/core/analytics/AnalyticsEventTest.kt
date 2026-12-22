package com.core.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsEventTest {
    private val all = listOf(
        AnalyticsEvent.OnboardingStarted,
        AnalyticsEvent.OnboardingStepCompleted("welcome"),
        AnalyticsEvent.OnboardingCompleted,
        AnalyticsEvent.PermissionGranted("accessibility_service"),
        AnalyticsEvent.PermissionDenied("accessibility_service"),
        AnalyticsEvent.ActionTapped("LOCK"),
        AnalyticsEvent.ActionFailed("SCREENSHOT", "timeout"),
        AnalyticsEvent.ProUpsellViewed,
        AnalyticsEvent.ProUpsellClicked
    )

    @Test
    fun namesAreUniqueAndFitAnalyticsLimits() {
        assertEquals(all.size, all.map { it.name }.toSet().size)
        // Firebase: names and parameter keys up to 40 characters, letters, digits and underscores.
        val valid = Regex("[a-z][a-z0-9_]{0,39}")
        all.forEach { event ->
            assertTrue(event.name, valid.matches(event.name))
            event.params.keys.forEach { assertTrue(it, valid.matches(it)) }
        }
    }

    @Test
    fun actionFailedCarriesTheActionAndReason() {
        assertEquals(
            mapOf("action" to "SCREENSHOT", "reason" to "timeout"),
            AnalyticsEvent.ActionFailed("SCREENSHOT", "timeout").params
        )
    }
}
