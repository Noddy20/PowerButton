package com.core.designsystem.compose.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing

private val IconBadgeSize = 48.dp

/**
 * A tappable action on the Home grid (Figma "Action tile"): an icon badge above a label.
 * The tile fills the width it's given; the grid decides the column width.
 */
@Composable
fun ActionTile(
    label: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(BorderRadius.lg),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.smd)
        ) {
            Box(
                modifier = Modifier
                    .size(IconBadgeSize)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(BorderRadius.md)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    // The label names the action, so the icon is decorative.
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActionTilesSample() {
    Surface {
        Row(
            modifier = Modifier.padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.smd)
        ) {
            ActionTile(label = "Lock", icon = PowerButtonIcons.Lock, onClick = {}, modifier = Modifier.weight(1f))
            ActionTile(label = "Power menu", icon = PowerButtonIcons.Power, onClick = {
            }, modifier = Modifier.weight(1f))
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun ActionTileLightPreview() {
    PowerButtonTheme(darkTheme = false) { ActionTilesSample() }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun ActionTileDarkPreview() {
    PowerButtonTheme(darkTheme = true) { ActionTilesSample() }
}
