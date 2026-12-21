package com.core.ads

/** What kind of press reached the gate. */
enum class Press {
    /** Any action but volume. Every press counts. */
    ACTION,

    /** Volume up, down or mute. A run of quick presses counts once, since changing volume takes several. */
    VOLUME,

    /** A screenshot. Counts like [ACTION]; after an ad it waits for the ad to leave the screen. */
    SCREENSHOT
}

/**
 * Decides whether an interstitial ad comes before an action. In the free build it shows one,
 * when it's loaded, every few counted presses, and runs the action once the ad is closed. In the
 * other builds it runs the action at once.
 */
interface InterstitialGate {
    /** Runs [action], after an interstitial ad when one is due. Returns once [action] has run. */
    suspend fun run(press: Press, action: suspend () -> Unit)
}
