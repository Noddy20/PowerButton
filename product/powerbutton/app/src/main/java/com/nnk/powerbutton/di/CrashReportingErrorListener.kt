package com.nnk.powerbutton.di

import com.core.crashreporting.CrashReporter
import com.core.crashreporting.LoggedError
import com.core.logger.Logger

/**
 * Sends a logged error to [crashReporter] as a non-fatal report. An error logged without an
 * exception is reported as a [LoggedError] carrying its message, so it still has a stack trace.
 */
internal class CrashReportingErrorListener(private val crashReporter: CrashReporter) : Logger.ErrorListener {
    override fun onError(message: String?, t: Throwable?) {
        crashReporter.recordNonFatal(t ?: LoggedError(message.orEmpty()), message)
    }
}
