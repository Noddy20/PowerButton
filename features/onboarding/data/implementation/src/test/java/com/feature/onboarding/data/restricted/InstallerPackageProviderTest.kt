package com.feature.onboarding.data.restricted

import android.content.Context
import android.content.pm.InstallSourceInfo
import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class InstallerPackageProviderTest {
    private val installSource = mock<InstallSourceInfo> {
        on { installingPackageName } doReturn "com.android.vending"
    }

    @Suppress("DEPRECATION")
    private val packageManager = mock<PackageManager> {
        on { getInstallSourceInfo(PACKAGE) } doReturn installSource
        on { getInstallerPackageName(PACKAGE) } doReturn "org.fdroid.fdroid"
    }

    private val context = mock<Context> {
        on { packageManager } doReturn packageManager
        on { packageName } doReturn PACKAGE
    }

    @Test
    @Suppress("DEPRECATION")
    fun androidElevenAndUpUsesTheInstallSourceInfo() {
        assertEquals("com.android.vending", InstallerPackageProvider(context, sdkInt = 30).installerPackageName())
        verify(packageManager, never()).getInstallerPackageName(PACKAGE)
    }

    @Test
    fun androidTenAndBelowUsesTheDeprecatedLookup() {
        assertEquals("org.fdroid.fdroid", InstallerPackageProvider(context, sdkInt = 29).installerPackageName())
        verify(packageManager, never()).getInstallSourceInfo(PACKAGE)
    }

    @Test
    fun anUnknownInstallerIsNull() {
        val unknown = mock<InstallSourceInfo>()
        val unknownPackageManager = mock<PackageManager> { on { getInstallSourceInfo(PACKAGE) } doReturn unknown }
        val unknownContext = mock<Context> {
            on { packageManager } doReturn unknownPackageManager
            on { packageName } doReturn PACKAGE
        }

        assertNull(InstallerPackageProvider(unknownContext, sdkInt = 33).installerPackageName())
    }

    private companion object {
        const val PACKAGE = "com.nnk.powerbutton"
    }
}
