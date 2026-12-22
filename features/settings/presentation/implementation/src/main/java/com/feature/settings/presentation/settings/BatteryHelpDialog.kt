package com.feature.settings.presentation.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.settings.presentation.R

/** Explains battery optimisation, with the system list and the phone maker's own steps. */
@Composable
internal fun BatteryHelpDialog(onOpenSettings: () -> Unit, onOpenSteps: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_battery_title)) },
        text = { Text(stringResource(R.string.settings_battery_help_body)) },
        confirmButton = {
            TextButton(onClick = onOpenSettings) { Text(stringResource(R.string.settings_battery_help_open_settings)) }
        },
        dismissButton = {
            TextButton(onClick = onOpenSteps) { Text(stringResource(R.string.settings_battery_help_steps)) }
        }
    )
}

@Preview(name = "Light", widthDp = 360, heightDp = 640)
@Composable
private fun BatteryHelpDialogPreview() {
    PowerButtonTheme(darkTheme = false) { BatteryHelpDialog(onOpenSettings = {}, onOpenSteps = {}, onDismiss = {}) }
}
