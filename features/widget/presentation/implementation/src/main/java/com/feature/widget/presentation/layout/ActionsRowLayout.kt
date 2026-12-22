package com.feature.widget.presentation.layout

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding

/** A widget button: an action's icon, its label for TalkBack, and what a tap does. */
internal data class WidgetButton(@DrawableRes val iconRes: Int, val label: String, val onClick: Action)

/**
 * One row of action buttons, from 2×1 to 5×1 cells. As many buttons as fit at 48 dp each are
 * shown, in order; the rest are left out.
 */
@Composable
internal fun ActionsRowLayout(buttons: List<WidgetButton>) {
    val shown = buttons.take(buttonsShownAt(LocalSize.current.width))
    Scaffold(modifier = GlanceModifier.padding(vertical = WIDGET_PADDING), horizontalPadding = WIDGET_PADDING) {
        SpacedRow(
            items = shown.map { button ->
                {
                    RectangularIconButton(
                        imageProvider = ImageProvider(button.iconRes),
                        onClick = button.onClick,
                        contentDescription = button.label,
                        modifier = GlanceModifier.fillMaxSize()
                    )
                }
            },
            spacing = ITEM_SPACING,
            modifier = GlanceModifier.fillMaxSize()
        )
    }
}

/** How many buttons a widget [widgetWidth] wide shows, inside its padding. */
internal fun buttonsShownAt(widgetWidth: Dp): Int = buttonsThatFit(widgetWidth - WIDGET_PADDING * 2)

/** How many [MIN_BUTTON_SIZE] buttons with [ITEM_SPACING] between them fit in [width]; at least one. */
internal fun buttonsThatFit(width: Dp): Int =
    ((width + ITEM_SPACING) / (MIN_BUTTON_SIZE + ITEM_SPACING)).toInt().coerceAtLeast(1)

/** The smallest touch target that stays accessible. */
private val MIN_BUTTON_SIZE = 48.dp
private val WIDGET_PADDING = 12.dp
private val ITEM_SPACING = 8.dp
