package com.nnk.powerbutton.di

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditionModuleTest {
    private val edition = EditionModule.providesAppEdition()

    @Test
    fun playPaidHasShortcutsAndNoAds() {
        assertEquals("PowerButton Pro", edition.editionName)
        assertFalse(edition.showsAds)
        assertTrue(edition.hasShortcuts)
        assertNull(edition.proStoreUri)
    }
}
