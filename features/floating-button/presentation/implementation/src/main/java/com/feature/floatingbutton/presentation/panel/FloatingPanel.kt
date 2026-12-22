package com.feature.floatingbutton.presentation.panel

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.feature.actions.domain.model.Action
import com.feature.actions.presentation.iconRes
import com.feature.actions.presentation.labelRes
import com.feature.floatingbutton.presentation.R

/**
 * The expanded floating button over a scrim. The panel sits on the bubble's side, centred on
 * [anchorCenterY] (pixels from the top) but kept on screen. Tapping the scrim or ✕ closes it.
 */
@Composable
internal fun FloatingPanelOverlay(
    actions: List<Action>,
    onRight: Boolean,
    anchorCenterY: Int,
    onAction: (Action) -> Unit,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SCRIM)
                // The close button gives TalkBack users a labelled way out, so the scrim needs none.
                .clickable(
                    interactionSource = remember {
                        MutableInteractionSource()
                    },
                    indication = null,
                    onClick = onClose
                )
        )
        PanelPlacement(onRight = onRight, anchorCenterY = anchorCenterY, edgeMargin = Spacing.smd) {
            FloatingPanel(actions = actions, onAction = onAction, onClose = onClose)
        }
    }
}

/** The column of action buttons and ✕. */
@Composable
internal fun FloatingPanel(
    actions: List<Action>,
    onAction: (Action) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(PANEL_RADIUS),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            actions.forEach { action ->
                // Lock, the main action, stands out as the filled one.
                val colors = MaterialTheme.colorScheme
                val isLock = action == Action.LOCK
                PanelButton(
                    label = stringResource(action.labelRes),
                    icon = action.iconRes,
                    container = if (isLock) colors.primary else colors.primaryContainer,
                    content = if (isLock) colors.onPrimary else colors.onPrimaryContainer,
                    onClick = { onAction(action) }
                )
            }
            PanelButton(
                label = stringResource(R.string.floating_panel_close),
                icon = PowerButtonIcons.Close,
                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                content = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onClose
            )
        }
    }
}

/** A round button with a content description and its label as a long-press tooltip. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PanelButton(label: String, @DrawableRes icon: Int, container: Color, content: Color, onClick: () -> Unit) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Start),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState()
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = container,
            contentColor = content,
            modifier = Modifier.size(BUTTON_SIZE)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(icon), contentDescription = label)
            }
        }
    }
}

/** Places its one child against the left or right edge, centred on [anchorCenterY] but on screen. */
@Composable
private fun PanelPlacement(onRight: Boolean, anchorCenterY: Int, edgeMargin: Dp, content: @Composable () -> Unit) {
    Layout(content = content, modifier = Modifier.fillMaxSize()) { measurables, constraints ->
        val panel = measurables.single().measure(constraints.copy(minWidth = 0, minHeight = 0))
        val margin = edgeMargin.roundToPx()
        layout(constraints.maxWidth, constraints.maxHeight) {
            val x = if (onRight) constraints.maxWidth - panel.width - margin else margin
            val y = (anchorCenterY - panel.height / 2).coerceIn(
                0,
                (constraints.maxHeight - panel.height).coerceAtLeast(0)
            )
            panel.place(x, y)
        }
    }
}

private val SCRIM = Color.Black.copy(alpha = 0.16f)
private val PANEL_RADIUS = 32.dp
private val BUTTON_SIZE = 48.dp

@Preview(name = "Panel", widthDp = 360, heightDp = 800)
@Composable
private fun FloatingPanelOverlayPreview() {
    PowerButtonTheme(darkTheme = false) {
        FloatingPanelOverlay(actions = Action.entries, onRight = true, anchorCenterY = 1000, onAction = {
        }, onClose = {})
    }
}

@Preview(name = "Panel dark, left edge", widthDp = 360, heightDp = 800)
@Composable
private fun FloatingPanelOverlayDarkPreview() {
    PowerButtonTheme(darkTheme = true) {
        FloatingPanelOverlay(actions = Action.entries, onRight = false, anchorCenterY = 300, onAction = {
        }, onClose = {})
    }
}
