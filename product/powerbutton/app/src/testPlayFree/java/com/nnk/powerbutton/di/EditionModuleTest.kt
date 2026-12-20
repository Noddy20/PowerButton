package com.nnk.powerbutton.di

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditionModuleTest {
    private val edition = EditionModule.providesAppEdition()

    @Test
    fun playFreeShowsAdsAndLinksToPro() {
        assertEquals("PowerButton", edition.editionName)
        assertTrue(edition.showsAds)
        assertFalse(edition.hasShortcuts)
        assertEquals("market://details?id=com.nnk.powerbutton.pro", edition.proStoreUri)
    }
}
