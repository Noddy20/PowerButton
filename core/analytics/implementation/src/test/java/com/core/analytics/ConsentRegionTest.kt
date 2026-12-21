package com.core.analytics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentRegionTest {
    @Test
    fun theEeaTheUkAndSwitzerlandNeedAnOptIn() {
        listOf("de", "FR", "no", "is", "gb", "ch").forEach { assertTrue(it, ConsentRegion.needsOptIn(listOf(it))) }
    }

    @Test
    fun otherCountriesDont() {
        listOf("us", "IN", "br", "jp").forEach { assertFalse(it, ConsentRegion.needsOptIn(listOf(it))) }
    }

    @Test
    fun theSimWinsThenTheNetworkThenTheLocale() {
        assertFalse(ConsentRegion.needsOptIn(listOf("us", "de", "FR")))
        assertTrue(ConsentRegion.needsOptIn(listOf("", "de", "US")))
        assertFalse(ConsentRegion.needsOptIn(listOf(null, " ", "US")))
    }

    @Test
    fun anUnknownCountryNeedsAnOptIn() {
        assertTrue(ConsentRegion.needsOptIn(listOf(null, "", "")))
    }
}
