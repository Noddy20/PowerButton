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
    fun withoutAListenerErrorsOnlyLog() {
        Logger.e("Saving failed")

        assertEquals(emptyList<Pair<String?, Throwable?>>(), errors)
    }
}
