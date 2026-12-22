package com.core.crashreporting

/**
 * Crash reporting. The Play builds send crashes and non-fatal errors to Crashlytics when the
 * user's consent allows it; the F-Droid build sends nothing. Reports hold the stack trace, device
 * model and OS version, never screen content or user input.
 */
interface CrashReporter {
    /** Reports an error the app recovered from. [message] says what the app was doing. */
    fun recordNonFatal(t: Throwable, message: String? = null)
}

/** Stands in for the stack trace of an error that was logged without an exception. */
class LoggedError(message: String) : Exception(message)
