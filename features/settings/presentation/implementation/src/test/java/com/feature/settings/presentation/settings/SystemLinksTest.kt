package com.feature.settings.presentation.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SystemLinksTest {
    @Test
    fun theManufacturerPicksItsPage() {
        assertEquals("https://dontkillmyapp.com/samsung", dontKillMyAppUrl("samsung"))
        assertEquals("https://dontkillmyapp.com/xiaomi", dontKillMyAppUrl("Xiaomi"))
        assertEquals("https://dontkillmyapp.com/hmd-global", dontKillMyAppUrl(" HMD Global "))
    }

    @Test
    fun anUnknownManufacturerOpensTheHomePage() {
        assertEquals("https://dontkillmyapp.com/", dontKillMyAppUrl(null))
        assertEquals("https://dontkillmyapp.com/", dontKillMyAppUrl("  "))
    }
}
