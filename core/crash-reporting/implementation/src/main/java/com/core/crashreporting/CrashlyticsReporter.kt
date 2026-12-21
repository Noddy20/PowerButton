package com.core.crashreporting

import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Sends reports to Crashlytics, which keeps them until collection is turned on and drops them if
 * it never is. A build without Firebase config has no FirebaseApp, and then nothing is recorded.
 */
internal class CrashlyticsReporter(private val firebaseApps: () -> List<FirebaseApp>) : CrashReporter {
    private val crashlytics: FirebaseCrashlytics? by lazy {
        if (firebaseApps().isEmpty()) null else FirebaseCrashlytics.getInstance()
    }

    override fun recordNonFatal(t: Throwable, message: String?) {
        val crashlytics = crashlytics ?: return
        message?.let(crashlytics::log)
        crashlytics.recordException(t)
    }

    /** Collection follows the analytics consent. */
    fun setCollectionEnabled(enabled: Boolean) {
        crashlytics?.isCrashlyticsCollectionEnabled = enabled
    }
}
