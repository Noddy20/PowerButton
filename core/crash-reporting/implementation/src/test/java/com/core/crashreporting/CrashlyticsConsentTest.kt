package com.core.crashreporting

import com.core.analytics.FakeAnalyticsConsent
import com.core.testutils.base.BaseCoroutineUnitTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CrashlyticsConsentTest : BaseCoroutineUnitTest() {
    @Test
    fun collectionFollowsTheAnalyticsConsent() = runTest(mainCoroutineRule.testDispatcher) {
        val consent = FakeAnalyticsConsent()
        val enabled = mutableListOf<Boolean>()
        CrashlyticsConsent(consent, dispatchersProvider) { enabled += it }.onAppStart()
        runCurrent()

        consent.setGranted(true)
        runCurrent()
        consent.setGranted(false)
        runCurrent()

        assertEquals(listOf(false, true, false), enabled)
    }
}
