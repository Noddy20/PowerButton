package com.feature.onboarding.domain.usecase

import com.feature.onboarding.data.repository.OnboardingRepository
import kotlinx.coroutines.flow.MutableStateFlow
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
}

private class FakeOnboardingRepository : OnboardingRepository {
    override val isCompleted = MutableStateFlow(false)

    override suspend fun setCompleted() {
        isCompleted.value = true
    }
}
