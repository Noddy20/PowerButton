package com.feature.actions.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ActionTest {
    @Test
    fun onlyGlobalActionsNeedTheAccessibilityService() {
        val needsService = Action.entries.filter { it.needsService }.toSet()

        assertEquals(setOf(Action.LOCK, Action.POWER_MENU, Action.SCREENSHOT), needsService)
    }
}
