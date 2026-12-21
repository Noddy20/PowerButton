package com.feature.onboarding.data.restricted

import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/** Reads which app installed this one, or null when the system does not say. */
internal class InstallerPackageProvider(private val context: Context, private val sdkInt: Int) {

    // minSdk is 28; getInstallSourceInfo needs 30.
    @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.R)
    private val hasInstallSourceInfo: Boolean
        get() = sdkInt >= Build.VERSION_CODES.R

    fun installerPackageName(): String? = if (hasInstallSourceInfo) {
        context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getInstallerPackageName(context.packageName)
    }
}
