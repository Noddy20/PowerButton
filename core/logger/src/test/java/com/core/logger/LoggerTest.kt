package com.core.logger

import com.core.testutils.rule.AndroidLogRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoggerTest {
    @get:Rule
    val logRule = AndroidLogRule()

    private val errors = mutableListOf<Pair<String?, Throwable?>>()

    @After
    fun tearDown() {
        Logger.errorListener = null
    }

    @Test
    fun errorsReachTheListenerAndWarningsDont() {
        val failure = IllegalStateException("boom")
        Logger.errorListener = Logger.ErrorListener { message, t -> errors += message to t }

        Logger.e("Saving failed", failure)
        Logger.e(failure)
        Logger.w("Expected on some phones", failure)

        assertEquals(listOf("Saving failed" to failure, null to failure), errors)
    }

    @Test
    fun removingTheListenerStopsReportsAndErrorsStillLog() {
        Logger.errorListener = Logger.ErrorListener { message, t -> errors += message to t }
        Logger.e("First")
        Logger.errorListener = null

        Logger.e("Second")

        assertEquals(listOf<Pair<String?, Throwable?>>("First" to null), errors)
    }

    @Test
    fun aListenerThatThrowsDoesntReachTheCaller() {
        Logger.errorListener = Logger.ErrorListener { _, _ -> error("reporter down") }

        Logger.e("Saving failed")
    }

    @Test
    fun anErrorLoggedByTheListenerIsntSentBackToIt() {
        Logger.errorListener = Logger.ErrorListener { message, t ->
            errors += message to t
            Logger.e("Reporting failed")
        }

        Logger.e("Saving failed")

        assertEquals(listOf<Pair<String?, Throwable?>>("Saving failed" to null), errors)
    }
}
