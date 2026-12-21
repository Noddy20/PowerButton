package com.feature.onboarding.data.restricted

/**
 * Android 13+ blocks turning on the Accessibility service of an app that wasn't installed by an
 * app store until the user allows "restricted settings" in App info. Android doesn't say whether
 * it applies, so this answers whether it may.
 */
interface RestrictedSettingsRepository {
    fun mayBlockAccessibility(): Boolean
}
