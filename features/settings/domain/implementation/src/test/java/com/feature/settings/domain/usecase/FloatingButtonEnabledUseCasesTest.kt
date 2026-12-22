package com.feature.settings.domain.usecase

import com.feature.floatingbutton.data.bubble.BubbleSize
import com.feature.floatingbutton.data.repository.FakeFloatingButtonSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingButtonEnabledUseCasesTest {
    private val repository = FakeFloatingButtonSettingsRepository()
    private val observe = ObserveFloatingButtonEnabledUseCaseImpl(repository)
    private val set = SetFloatingButtonEnabledUseCaseImpl(repository)

    @Test
    fun followsTheStoredSwitch() = runTest {
        assertFalse(observe().first())

        set(true)

        assertTrue(observe().first())
    }

    @Test
    fun showingTheHiddenBubbleClearsBubbleHidden() = runTest {
        repository.setBubbleHidden(true)

        ShowHiddenFloatingButtonUseCaseImpl(repository)()

        assertFalse(repository.isBubbleHidden.value)
    }

    @Test
    fun theBubbleSizeIsReadAndSaved() = runTest {
        SetBubbleSizeUseCaseImpl(repository)(BubbleSize.SMALL)

        assertEquals(BubbleSize.SMALL, ObserveBubbleSizeUseCaseImpl(repository)().first())
    }

    @Test
    fun startOnBootIsReadAndSaved() = runTest {
        SetStartOnBootUseCaseImpl(repository)(false)

        assertFalse(ObserveStartOnBootUseCaseImpl(repository)().first())
    }
}
