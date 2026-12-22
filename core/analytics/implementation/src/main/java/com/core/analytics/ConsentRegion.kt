package com.core.analytics

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale

/**
 * Where the user is, as far as consent goes: from the SIM and the network. The locale says
 * nothing about where a phone is, so it isn't used.
 */
internal class ConsentRegion(private val context: Context) {
    fun needsOptIn(): Boolean {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        return needsOptIn(sim = telephony?.simCountryIso, network = telephony?.networkCountryIso)
    }

    companion object {
        /** The EU, the rest of the EEA, the UK and Switzerland. */
        private val OPT_IN_COUNTRIES = setOf(
            "AT", "BE", "BG", "HR", "CY", "CZ", "DK", "EE", "FI", "FR", "DE", "GR", "HU", "IE", "IT",
            "LV", "LT", "LU", "MT", "NL", "PL", "PT", "RO", "SK", "SI", "ES", "SE",
            "IS", "LI", "NO",
            "GB",
            "CH"
        )

        /**
         * An opt-in when either country needs one, so a phone roaming in or out of the EEA asks.
         * With neither known, such as a Wi-Fi tablet, opt-in is the safe answer.
         */
        fun needsOptIn(sim: String?, network: String?): Boolean {
            val known = listOf(sim, network).filterNot { it.isNullOrBlank() }.map { it!!.uppercase(Locale.ROOT) }
            return known.isEmpty() || known.any { it in OPT_IN_COUNTRIES }
        }
    }
}
