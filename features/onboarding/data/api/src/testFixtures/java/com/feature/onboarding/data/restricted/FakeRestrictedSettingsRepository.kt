package com.feature.onboarding.data.restricted

/** Answers with [mayBlock]. */
class FakeRestrictedSettingsRepository(var mayBlock: Boolean = false) : RestrictedSettingsRepository {
    override fun mayBlockAccessibility() = mayBlock
}
