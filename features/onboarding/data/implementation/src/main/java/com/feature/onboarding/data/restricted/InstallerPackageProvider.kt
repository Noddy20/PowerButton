package com.feature.onboarding.data.restricted

import android.content.Context
import android.os.Build

/** Reads which app installed this one, or null when the system does not say. */
internal class InstallerPackageProvider(private val context: Context, private val sdkInt: Int) {

    fun installerPackageName(): String? = // minSdk is 28; getInstallSourceInfo needs 30.
        if (sdkInt >= Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getInstallerPackageName(context.packageName)
        }
}
