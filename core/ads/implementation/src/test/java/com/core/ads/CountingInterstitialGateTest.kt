package com.core.ads

import com.core.storage.preference.FakePreference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CountingInterstitialGateTest {
    private val preference = FakePreference()
    private var isAdReady = true
    private var canShowAd = true
    private var time = 0L
    private val events = mutableListOf<String>()

    private val gate = CountingInterstitialGate(
        preference = preference,
        isAdReady = { isAdReady },
        showAd = {
            events += "ad"
            canShowAd
        },
        now = { time }
    )

    private suspend fun press(press: Press = Press.ACTION, afterMillis: Long = 10_000L) {
        time += afterMillis
        gate.run(press) { events += "action" }
    }

    @Test
    fun theThirdPressShowsTheAdThenRunsTheAction() = runTest {
        press()
        press()
        press()

        assertEquals(listOf("action", "action", "ad", "action"), events)
    }

    @Test
    fun adsNeverComeTwiceInARow() = runTest {
        repeat(7) { press() }

        assertEquals(
            listOf("action", "action", "ad", "action", "action", "action", "ad", "action", "action"),
            events
        )
    }

    @Test
    fun withNoAdLoadedTheActionRunsAndTheNextPressTriesAgain() = runTest {
        press()
        press()
        isAdReady = false
        press()
        isAdReady = true
        press()

        assertEquals(listOf("action", "action", "action", "ad", "action"), events)
    }

    @Test
    fun anAdThatCantShowKeepsTheCount() = runTest {
        press()
        press()
        canShowAd = false
        press()
        canShowAd = true
        press()

        assertEquals(listOf("action", "action", "ad", "action", "ad", "action"), events)
    }

    @Test
    fun quickVolumePressesCountOnce() = runTest {
        press(Press.VOLUME)
        repeat(5) { press(Press.VOLUME, afterMillis = 1_000L) }
        press(Press.VOLUME, afterMillis = 1_000L)

        // Seven presses a second apart are one run, so no ad is due yet.
        assertEquals(List(7) { "action" }, events)
    }

    @Test
    fun volumePressesFurtherApartEachCount() = runTest {
        press(Press.VOLUME)
        press(Press.VOLUME, afterMillis = 3_000L)
        press(Press.VOLUME, afterMillis = 3_000L)

        assertEquals(listOf("action", "action", "ad", "action"), events)
    }

    @Test
    fun aScreenshotAfterAnAdWaitsForTheAdToLeave() = runTest {
        press()
        press()
        val start = testScheduler.currentTime

        gate.run(Press.SCREENSHOT) { events += "screenshot at ${testScheduler.currentTime - start}" }

        assertEquals(listOf("action", "action", "ad", "screenshot at 300"), events)
    }

    @Test
    fun aScreenshotWithoutAnAdRunsAtOnce() = runTest {
        val start = testScheduler.currentTime

        gate.run(Press.SCREENSHOT) { events += "screenshot at ${testScheduler.currentTime - start}" }

        assertEquals(listOf("screenshot at 0"), events)
    }

    @Test
    fun theCountSurvivesARestart() = runTest {
        press()
        press()
        val restarted = CountingInterstitialGate(preference, { true }, {
            events += "ad"
            true
        }, { time })

        restarted.run(Press.ACTION) { events += "action" }

        assertEquals(listOf("action", "action", "ad", "action"), events)
    }

    @Test
    fun aQuickVolumePressWhenAnAdIsDueDoesntShowIt() = runTest {
        press()
        press()
        press(Press.VOLUME)
        // The ad came with the first volume press; quick ones after it don't count towards the next.
        press(Press.VOLUME, afterMillis = 500)
        press(Press.VOLUME, afterMillis = 500)

        assertEquals(listOf("action", "action", "ad", "action", "action", "action"), events)
        assertEquals(0, preference.getValueFlow(PreferencesKey.IntKey("ad_press_count"), -1).first())
    }

    @Test
    fun aVolumeBurstReachingAnAdShowsItOnlyOnACountedPress() = runTest {
        press()
        press(Press.VOLUME)
        press(Press.VOLUME, afterMillis = 500)
        press(Press.VOLUME, afterMillis = 500)

        assertEquals(listOf("action", "action", "action", "action"), events)
    }

    @Test
    fun anAdThatThrowsKeepsTheCount() = runTest {
        val throwing = CountingInterstitialGate(
            preference = preference,
            isAdReady = { true },
            showAd = { error("no activity") },
            now = { time }
        )
        repeat(2) { press() }

        runCatching { throwing.run(Press.ACTION) { events += "action" } }

        assertEquals(2, preference.getValueFlow(PreferencesKey.IntKey("ad_press_count"), -1).first())
    }
}
