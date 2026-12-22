package com.feature.widget.presentation.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.glance.GlanceModifier
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding

// Adapted from the Glance canonical toolbar layout's components.

/** Lays [items] out in a row of equal widths with [spacing] between them. */
@Composable
internal fun SpacedRow(
    items: List<@Composable () -> Unit>,
    spacing: Dp,
    modifier: GlanceModifier = GlanceModifier.fillMaxWidth()
) {
    // Split the spacing between neighbours.
    val padding = spacing / 2
    Column(modifier = modifier) {
        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            items.forEachIndexed { index, item ->
                val paddingModifier = when (index) {
                    0 -> GlanceModifier.padding(end = padding)
                    items.lastIndex -> GlanceModifier.padding(start = padding)
                    else -> GlanceModifier.padding(start = padding, end = padding)
                }
                Box(modifier = paddingModifier.fillMaxHeight().defaultWeight()) { item() }
            }
        }
    }
}
