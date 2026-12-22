package com.core.crashreporting

import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Sends reports to Crashlytics, which keeps them until collection is turned on and drops them if
 * it never is. A build without Firebase config has no FirebaseApp, and then nothing is recorded.
 */
internal class CrashlyticsReporter(findCrashlytics: () -> FirebaseCrashlytics?) : CrashReporter {
    private val crashlytics: FirebaseCrashlytics? by lazy(findCrashlytics)

    override fun recordNonFatal(t: Throwable, message: String?) {
        val crashlytics = crashlytics ?: return
        message?.let(crashlytics::log)
        crashlytics.recordException(t)
    }

    companion object {
        /** Crashlytics, or null when the build has no Firebase config and so no FirebaseApp. */
        fun find(firebaseApps: List<FirebaseApp>): FirebaseCrashlytics? =
            if (firebaseApps.isEmpty()) null else FirebaseCrashlytics.getInstance()
    }

    /** Collection follows the analytics consent. */
    fun setCollectionEnabled(enabled: Boolean) {
        crashlytics?.isCrashlyticsCollectionEnabled = enabled
    }
}
