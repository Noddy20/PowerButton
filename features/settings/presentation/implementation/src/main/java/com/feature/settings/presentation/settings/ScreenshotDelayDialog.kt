package com.feature.settings.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.feature.actions.domain.model.ScreenshotDelay
import com.feature.settings.presentation.R

/** Picks how long a screenshot waits after its button is tapped; a pick saves and closes it. */
@Composable
internal fun ScreenshotDelayDialog(
    selected: ScreenshotDelay,
    onPick: (ScreenshotDelay) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_screenshot_delay_title)) },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                Text(
                    text = stringResource(R.string.settings_screenshot_delay_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = Spacing.sm)
                )
                ScreenshotDelay.entries.forEach { delay ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = delay == selected, role = Role.RadioButton, onClick = {
                                onPick(delay)
                            })
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = delay == selected, onClick = null)
                        Text(
                            text = screenshotDelayLabel(delay),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = Spacing.md)
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_actions_shown_cancel)) }
        }
    )
}

/** "Off", or the delay in seconds. */
@Composable
internal fun screenshotDelayLabel(delay: ScreenshotDelay): String = if (delay == ScreenshotDelay.OFF) {
    stringResource(R.string.settings_screenshot_delay_off)
} else {
    pluralStringResource(R.plurals.settings_screenshot_delay_seconds, delay.seconds, delay.seconds)
}

@Preview(name = "Light", widthDp = 360, heightDp = 640)
@Composable
private fun ScreenshotDelayDialogPreview() {
    PowerButtonTheme(darkTheme = false) {
        ScreenshotDelayDialog(selected = ScreenshotDelay.THREE, onPick = {}, onDismiss = {})
    }
}
