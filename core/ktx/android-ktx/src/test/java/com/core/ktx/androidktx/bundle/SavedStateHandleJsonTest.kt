package com.core.ktx.androidktx.bundle

import androidx.lifecycle.SavedStateHandle
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedStateHandleJsonTest {
    @Serializable
    data class Draft(val title: String, val count: Int)

    @Test
    fun aValueRoundTrips() {
        val handle = SavedStateHandle()

        handle.setSerializable("draft", Draft("Lock", 2))

        assertEquals(Draft("Lock", 2), handle.getSerializable<Draft>("draft"))
    }

    @Test
    fun unknownKeysFromAnOlderOrNewerShapeAreIgnored() {
        val handle = SavedStateHandle(mapOf("draft" to """{"title":"Lock","count":2,"removed":true}"""))

        assertEquals(Draft("Lock", 2), handle.getSerializable<Draft>("draft"))
    }
}
