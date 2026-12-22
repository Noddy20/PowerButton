package com.core.crashreporting

import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class CrashlyticsReporterTest {
    private val crashlytics = mock<FirebaseCrashlytics>()

    @Test
    fun theMessageIsLoggedBeforeTheException() {
        val failure = IllegalStateException("boom")

        CrashlyticsReporter { crashlytics }.recordNonFatal(failure, "Saving failed")

        inOrder(crashlytics) {
            verify(crashlytics).log("Saving failed")
            verify(crashlytics).recordException(failure)
        }
    }

    @Test
    fun withoutAMessageOnlyTheExceptionIsRecorded() {
        val failure = IllegalStateException("boom")

        CrashlyticsReporter { crashlytics }.recordNonFatal(failure, null)

        verify(crashlytics, never()).log(org.mockito.kotlin.any())
        verify(crashlytics).recordException(failure)
    }

    @Test
    fun collectionFollowsTheSwitch() {
        CrashlyticsReporter { crashlytics }.setCollectionEnabled(true)

        verify(crashlytics).isCrashlyticsCollectionEnabled = true
    }

    @Test
    fun withoutFirebaseConfigThereIsNoCrashlytics() {
        assertNull(CrashlyticsReporter.find(emptyList()))
        // Nothing to call, so nothing throws.
        CrashlyticsReporter { null }.recordNonFatal(IllegalStateException("boom"), "Saving failed")
    }
}
