package com.nnk.powerbutton.di

import com.core.crashreporting.FakeCrashReporter
import com.core.crashreporting.LoggedError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashReportingErrorListenerTest {
    private val reporter = FakeCrashReporter()
    private val listener = CrashReportingErrorListener(reporter)

    @Test
    fun anExceptionIsReportedWithItsMessage() {
        val failure = IllegalStateException("boom")

        listener.onError("Saving failed", failure)

        assertSame(failure, reporter.nonFatals.single().first)
        assertEquals("Saving failed", reporter.nonFatals.single().second)
    }

    @Test
    fun aMessageWithoutAnExceptionIsReportedAsALoggedError() {
        listener.onError("Saving failed", null)

        val (reported, message) = reporter.nonFatals.single()
        assertTrue(reported is LoggedError)
        assertEquals("Saving failed", reported.message)
        assertEquals("Saving failed", message)
    }

    @Test
    fun withNeitherItIsStillReported() {
        listener.onError(null, null)

        val (reported, message) = reporter.nonFatals.single()
        assertTrue(reported is LoggedError)
        assertEquals("", reported.message)
        assertEquals(null, message)
    }
}
