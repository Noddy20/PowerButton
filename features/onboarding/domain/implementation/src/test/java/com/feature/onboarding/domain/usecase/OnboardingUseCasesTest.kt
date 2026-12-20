package com.feature.onboarding.domain.usecase

import com.feature.onboarding.data.repository.FakeOnboardingRepository
import com.feature.onboarding.data.restricted.FakeRestrictedSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingUseCasesTest {
    private val repository = FakeOnboardingRepository()

    @Test
    fun completingOnboardingIsObserved() = runTest {
        val observe = ObserveOnboardingCompletedUseCaseImpl(repository)
        assertFalse(observe().first())

        CompleteOnboardingUseCaseImpl(repository)()

        assertTrue(observe().first())
    }

    @Test
    fun restrictedSettingsHelpFollowsTheRepository() {
        val restricted = FakeRestrictedSettingsRepository(mayBlock = true)
        val shouldOffer = ShouldOfferRestrictedSettingsHelpUseCaseImpl(restricted)
        assertTrue(shouldOffer())

        restricted.mayBlock = false
        assertFalse(shouldOffer())
    }
}
