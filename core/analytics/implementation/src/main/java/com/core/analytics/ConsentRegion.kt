package com.core.analytics

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale

/** Where the user is, as far as consent goes: from the SIM, then the network, then the locale. */
internal class ConsentRegion(private val context: Context) {
    fun needsOptIn(): Boolean {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        return needsOptIn(listOf(telephony?.simCountryIso, telephony?.networkCountryIso, Locale.getDefault().country))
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

        /** The first known country decides; with none known, opt-in is the safe answer. */
        fun needsOptIn(countries: List<String?>): Boolean {
            val country = countries.firstOrNull { !it.isNullOrBlank() }?.uppercase(Locale.ROOT) ?: return true
            return country in OPT_IN_COUNTRIES
        }
    }
}
