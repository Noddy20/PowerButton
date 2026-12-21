package com.core.testutils.rule

import android.util.Log
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.mockito.MockedStatic
import org.mockito.Mockito.mockStatic

/**
 * Stubs android.util.Log for the length of a test, so code that logs through Logger (ViewModels
 * do, through BaseViewModel) runs on the JVM. android.jar stubs throw otherwise.
 */
class AndroidLogRule : TestWatcher() {
    private var log: MockedStatic<Log>? = null

    override fun starting(description: Description) {
        log = mockStatic(Log::class.java)
    }

    override fun finished(description: Description) {
        log?.close()
        log = null
    }
}
