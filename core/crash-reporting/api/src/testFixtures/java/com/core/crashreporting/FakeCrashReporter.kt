package com.core.crashreporting

/** Records the reports. */
class FakeCrashReporter : CrashReporter {
    val nonFatals = mutableListOf<Pair<Throwable, String?>>()

    override fun recordNonFatal(t: Throwable, message: String?) {
        nonFatals += t to message
    }
}
