package com.feature.widget.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeScreenWidgetTest {
    @Test
    fun theReceiverNameMatchesItsClass() {
        assertEquals(PowerButtonWidgetReceiver::class.java.name, HomeScreenWidget.RECEIVER)
    }
}
