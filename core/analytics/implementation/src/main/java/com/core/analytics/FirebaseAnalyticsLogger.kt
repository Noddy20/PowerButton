package com.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Sends events to Firebase Analytics. Firebase is configured from string resources the build
 * generates; a build without that config has no FirebaseApp, and then nothing is sent.
 */
internal class FirebaseAnalyticsLogger(private val context: Context) : Analytics {
    private val firebase: FirebaseAnalytics? by lazy {
        if (FirebaseApp.getApps(context).isEmpty()) null else FirebaseAnalytics.getInstance(context)
    }

    override fun log(event: AnalyticsEvent) {
        val analytics = firebase ?: return
        val params = Bundle(event.params.size).apply { event.params.forEach { (key, value) -> putString(key, value) } }
        analytics.logEvent(event.name, params)
    }

    /** Grants or denies analytics storage in Consent Mode. The ad signals stay denied. */
    fun applyConsent(granted: Boolean) {
        val status = if (granted) FirebaseAnalytics.ConsentStatus.GRANTED else FirebaseAnalytics.ConsentStatus.DENIED
        firebase?.setConsent(mapOf(FirebaseAnalytics.ConsentType.ANALYTICS_STORAGE to status))
    }
}
