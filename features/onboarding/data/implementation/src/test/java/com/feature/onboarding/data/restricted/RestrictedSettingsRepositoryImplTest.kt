package com.feature.onboarding.data.restricted

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestrictedSettingsRepositoryImplTest {
    @Test
    fun androidTwelveNeverBlocks() {
        assertFalse(RestrictedSettingsRepositoryImpl(sdkInt = 32) { null }.mayBlockAccessibility())
    }

    @Test
    fun playInstallsAreExempt() {
        assertFalse(RestrictedSettingsRepositoryImpl(sdkInt = 33) { "com.android.vending" }.mayBlockAccessibility())
    }

    @Test
    fun otherInstallsOnAndroidThirteenMayBeBlocked() {
        assertTrue(RestrictedSettingsRepositoryImpl(sdkInt = 33) { "org.fdroid.fdroid" }.mayBlockAccessibility())
        assertTrue(RestrictedSettingsRepositoryImpl(sdkInt = 35) { null }.mayBlockAccessibility())
    }
}
