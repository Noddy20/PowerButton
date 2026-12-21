package com.feature.home.presentation.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StoreLinkTest {
    @Test
    fun aMarketLinkFallsBackToThePlayWebPage() {
        assertEquals(
            "https://play.google.com/store/apps/details?id=com.nnk.powerbutton.pro",
            playWebFallback("market://details?id=com.nnk.powerbutton.pro")
        )
    }

    @Test
    fun otherLinksHaveNoFallback() {
        assertNull(playWebFallback("https://play.google.com/store/apps/details?id=com.nnk.powerbutton.pro"))
        assertNull(playWebFallback("https://example.org/market://details"))
    }
}
