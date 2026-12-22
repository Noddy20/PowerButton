package com.feature.widget.presentation

import com.feature.actions.domain.model.Action
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RunWidgetActionCallbackTest {
    @Test
    fun actionsAreStoredByName() {
        Action.entries.forEach { assertEquals(it, actionNamed(it.name)) }
        assertNull(actionNamed("REMOVED_ACTION"))
    }
}
