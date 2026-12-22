package com.core.ads

/** Runs every action at once and records the presses. */
class FakeInterstitialGate : InterstitialGate {
    val presses = mutableListOf<Press>()

    override suspend fun run(press: Press, action: suspend () -> Unit) {
        presses += press
        action()
    }
}
