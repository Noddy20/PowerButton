package com.feature.widget.presentation.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.unit.ColorProvider

// Adapted from the Glance canonical toolbar layout's buttons.

/** A filled rectangle with a centred icon, labelled for TalkBack with [contentDescription]. */
@Composable
internal fun RectangularIconButton(
    imageProvider: ImageProvider,
    onClick: Action,
    contentDescription: String,
    modifier: GlanceModifier = GlanceModifier,
    iconSize: Dp = 24.dp,
    cornerRadius: Dp = 16.dp,
    backgroundColor: ColorProvider = GlanceTheme.colors.secondaryContainer,
    contentColor: ColorProvider = GlanceTheme.colors.onSecondaryContainer
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(backgroundColor)
            .cornerRadius(cornerRadius)
            .semantics { this.contentDescription = contentDescription }
            .clickable(onClick)
    ) {
        Image(
            provider = imageProvider,
            contentDescription = null,
            colorFilter = ColorFilter.tint(contentColor),
            modifier = GlanceModifier.size(iconSize)
        )
    }
}
