package com.core.ads

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Counts presses in `ad_press_count`, which survives restarts. Once [PRESSES_BEFORE_AD] presses
 * are counted, the next press shows the interstitial if one is loaded, runs the action when it's
 * closed and starts counting again. With no ad loaded the action runs at once and the count stays,
 * so the next press tries again. A reset count means two ads never come in a row.
 *
 * @param isAdReady whether an interstitial is loaded.
 * @param showAd shows the interstitial and returns once it's closed: true, or false if it couldn't
 * be shown.
 * @param now a monotonic clock in milliseconds, for the volume debounce.
 */
internal class CountingInterstitialGate(
    private val preference: Preference,
    private val isAdReady: () -> Boolean,
    private val showAd: suspend () -> Boolean,
    private val now: () -> Long
) : InterstitialGate {
    private val mutex = Mutex()
    private var lastVolumePressAt: Long? = null

    override suspend fun run(press: Press, action: suspend () -> Unit) {
        val countBefore = mutex.withLock {
            val count = preference.getValueFlow(KEY, 0).first()
            if (count >= PRESSES_BEFORE_AD && isAdReady()) {
                preference.setValue(KEY, 0)
                count
            } else {
                if (counts(press)) preference.setValue(KEY, count + 1)
                null
            }
        }
        // The count was reset before the ad, so a press made while it shows doesn't see one due.
        if (countBefore != null) {
            if (!showAd()) {
                preference.setValue(KEY, countBefore)
            } else if (press == Press.SCREENSHOT) {
                // So the closing ad isn't in the screenshot.
                delay(SCREENSHOT_AFTER_AD_MILLIS)
            }
        }
        action()
    }

    /** Volume presses within [VOLUME_DEBOUNCE_MILLIS] of the previous volume press count as one. */
    private fun counts(press: Press): Boolean {
        if (press != Press.VOLUME) return true
        val at = now()
        val previous = lastVolumePressAt
        lastVolumePressAt = at
        return previous == null || at - previous >= VOLUME_DEBOUNCE_MILLIS
    }

    companion object {
        const val PRESSES_BEFORE_AD = 2
        const val VOLUME_DEBOUNCE_MILLIS = 3_000L
        const val SCREENSHOT_AFTER_AD_MILLIS = 300L
        private val KEY = PreferencesKey.IntKey("ad_press_count")
    }
}
