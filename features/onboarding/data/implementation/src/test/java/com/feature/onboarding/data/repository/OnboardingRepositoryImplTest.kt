package com.feature.onboarding.data.repository

import com.core.storage.preference.FakePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingRepositoryImplTest {
    private val preference = FakePreference()
    private val repository = OnboardingRepositoryImpl(preference)

    @Test
    fun isNotCompletedAtFirst() = runTest {
        assertFalse(repository.isCompleted.first())
    }

    @Test
    fun setCompletedStoresOnboardingCompleted() = runTest {
        repository.setCompleted()

        assertTrue(repository.isCompleted.first())
        assertEquals(mapOf("onboarding_completed" to true), preference.values.value)
    }
}
