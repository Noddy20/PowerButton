package com.nnk.powerbutton.di

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Test

class NoShortcutsModuleTest {
    @Test
    fun theFloatingButtonStaysOff() = runTest {
        val repository = NoShortcutsModule.providesFloatingButtonSettingsRepository()

        repository.setEnabled(true)

        assertFalse(repository.isEnabled.first())
    }
}
