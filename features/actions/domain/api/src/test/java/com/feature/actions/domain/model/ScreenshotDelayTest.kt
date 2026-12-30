package com.feature.actions.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenshotDelayTest {
    @Test
    fun eachDelayReadsBackFromItsSeconds() {
        ScreenshotDelay.entries.forEach { assertEquals(it, ScreenshotDelay.ofSeconds(it.seconds)) }
    }

    @Test
    fun secondsThisVersionDoesntOfferAreOff() {
        assertEquals(ScreenshotDelay.OFF, ScreenshotDelay.ofSeconds(7))
        assertEquals(ScreenshotDelay.OFF, ScreenshotDelay.ofSeconds(-1))
    }
}
