package com.feature.widget.presentation.layout

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionsRowLayoutTest {
    @Test
    fun aButtonNeeds48dpAndSpacing() {
        assertEquals(1, buttonsThatFit(40.dp))
        assertEquals(1, buttonsThatFit(103.dp))
        assertEquals(2, buttonsThatFit(104.dp))
        // 4 cells, less padding: every action fits.
        assertEquals(6, buttonsThatFit(330.dp))
    }
}
