package com.core.designsystem.compose.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing

/**
 * A Settings row: a leading icon, a title with an optional summary, and a trailing slot.
 * Use [SwitchListItem], [ButtonListItem] or [NavigationListItem] for the Figma variants.
 */
@Composable
fun SettingsListItem(
    title: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    summary: String? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md, vertical = Spacing.sm + Spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing()
    }
}

/** A row that toggles a setting. The whole row is the switch's touch target. */
@Composable
fun SwitchListItem(
    title: String,
    @DrawableRes icon: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true
) {
    SettingsListItem(
        title = title,
        icon = icon,
        summary = summary,
        modifier = modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange
        )
    ) {
        // The row handles the toggle, so the switch itself takes no input.
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** A row with a trailing text button, such as "Fix" for battery optimisation. */
@Composable
fun ButtonListItem(
    title: String,
    @DrawableRes icon: Int,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null
) {
    SettingsListItem(title = title, icon = icon, summary = summary, modifier = modifier) {
        AppButton(text = buttonText, onClick = onButtonClick, style = AppButtonStyle.Text)
    }
}

/** A row that opens something else, with the trailing "more" icon from the designs. */
@Composable
fun NavigationListItem(
    title: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null
) {
    SettingsListItem(
        title = title,
        icon = icon,
        summary = summary,
        modifier = modifier.clickable(role = Role.Button, onClick = onClick)
    ) {
        Icon(
            painter = painterResource(PowerButtonIcons.More),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsListSample() {
    Surface {
        Column {
            SectionHeader(text = "Actions")
            NavigationListItem(
                title = "Actions shown",
                summary = "Lock, Power menu, Volume, Screenshot",
                icon = PowerButtonIcons.Lock,
                onClick = {}
            )
            SectionHeader(text = "Feedback")
            SwitchListItem(
                title = "Haptic feedback",
                summary = "Vibrate on tap",
                icon = PowerButtonIcons.Vibrate,
                checked = true,
                onCheckedChange = {}
            )
            SwitchListItem(
                title = "Start on boot",
                summary = "Show the button after restart",
                icon = PowerButtonIcons.Restart,
                checked = false,
                onCheckedChange = {}
            )
            SectionHeader(text = "Reliability")
            ButtonListItem(
                title = "Battery optimisation",
                summary = "Keep PowerButton running in background",
                icon = PowerButtonIcons.Battery,
                buttonText = "Fix",
                onButtonClick = {}
            )
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun SettingsListLightPreview() {
    PowerButtonTheme(darkTheme = false) { SettingsListSample() }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun SettingsListDarkPreview() {
    PowerButtonTheme(darkTheme = true) { SettingsListSample() }
}
