package com.core.crashreporting

import org.junit.Test

class CrashlyticsReporterTest {
    @Test
    fun withoutFirebaseConfigNothingIsRecorded() {
        val reporter = CrashlyticsReporter { emptyList() }

        // Would throw if it reached Crashlytics without a FirebaseApp.
        reporter.recordNonFatal(IllegalStateException("boom"), "Saving failed")
        reporter.setCollectionEnabled(true)
    }
}
