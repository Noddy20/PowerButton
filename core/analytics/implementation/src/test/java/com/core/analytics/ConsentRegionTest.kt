package com.core.analytics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentRegionTest {
    @Test
    fun theEeaTheUkAndSwitzerlandNeedAnOptIn() {
        listOf("de", "FR", "no", "is", "gb", "ch").forEach {
            assertTrue(it, ConsentRegion.needsOptIn(sim = it, network = it))
        }
    }

    @Test
    fun otherCountriesDont() {
        listOf("us", "IN", "br", "jp").forEach { assertFalse(it, ConsentRegion.needsOptIn(sim = it, network = it)) }
    }

    @Test
    fun roamingInOrOutOfTheEeaNeedsAnOptIn() {
        assertTrue(ConsentRegion.needsOptIn(sim = "us", network = "de"))
        assertTrue(ConsentRegion.needsOptIn(sim = "de", network = "us"))
    }

    @Test
    fun oneKnownCountryDecides() {
        assertFalse(ConsentRegion.needsOptIn(sim = "", network = "us"))
        assertTrue(ConsentRegion.needsOptIn(sim = null, network = "fr"))
    }

    @Test
    fun withNoSimAndNoNetworkItNeedsAnOptIn() {
        assertTrue(ConsentRegion.needsOptIn(sim = null, network = " "))
    }
}
