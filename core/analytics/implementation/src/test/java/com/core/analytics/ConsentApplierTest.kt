package com.core.analytics

import com.core.testutils.base.BaseCoroutineUnitTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ConsentApplierTest : BaseCoroutineUnitTest() {
    @Test
    fun everyChangeIsApplied() = runTest(mainCoroutineRule.testDispatcher) {
        val consent = FakeAnalyticsConsent()
        val applied = mutableListOf<Boolean>()
        ConsentApplier(consent, dispatchersProvider) { applied += it }.onAppStart()
        runCurrent()

        consent.isGranted.value = true
        runCurrent()
        consent.isGranted.value = true
        runCurrent()
        consent.isGranted.value = false
        runCurrent()

        assertEquals(listOf(false, true, false), applied)
    }
}
