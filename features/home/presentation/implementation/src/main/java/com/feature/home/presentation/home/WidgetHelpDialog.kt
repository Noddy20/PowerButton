package com.feature.home.presentation.home

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.home.presentation.R

/** How to add the widget by hand, when the launcher can't pin it for us. */
@Composable
internal fun WidgetHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_widget_help_title)) },
        text = { Text(stringResource(R.string.home_widget_help_body)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.home_tiles_help_ok)) } }
    )
}

@Preview(name = "Light", widthDp = 360, heightDp = 640)
@Composable
private fun WidgetHelpDialogPreview() {
    PowerButtonTheme(darkTheme = false) { WidgetHelpDialog(onDismiss = {}) }
}
