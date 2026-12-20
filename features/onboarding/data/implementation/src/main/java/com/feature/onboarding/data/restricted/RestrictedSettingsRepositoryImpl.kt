package com.feature.onboarding.data.restricted

import android.os.Build

/**
 * [installerPackage] is the package that installed this app, or null when unknown. Only Google
 * Play installs are known to be exempt, so anything else on Android 13+ may be blocked. Showing
 * help that turns out not to be needed is harmless; missing it leaves the user stuck.
 */
internal class RestrictedSettingsRepositoryImpl(private val sdkInt: Int, private val installerPackage: () -> String?) :
    RestrictedSettingsRepository {

    override fun mayBlockAccessibility(): Boolean =
        sdkInt >= Build.VERSION_CODES.TIRAMISU && installerPackage() != PLAY_STORE_PACKAGE

    private companion object {
        const val PLAY_STORE_PACKAGE = "com.android.vending"
    }
}
