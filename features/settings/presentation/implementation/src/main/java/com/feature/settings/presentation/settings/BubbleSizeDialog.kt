package com.feature.settings.presentation.settings

import androidx.annotation.StringRes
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.feature.floatingbutton.data.bubble.BubbleSize
import com.feature.settings.presentation.R

/** Picks the floating button's size; a pick saves and closes it. */
@Composable
internal fun BubbleSizeDialog(selected: BubbleSize, onPick: (BubbleSize) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_bubble_size_title)) },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                BubbleSize.entries.forEach { size ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = size == selected, role = Role.RadioButton, onClick = {
                                onPick(size)
                            })
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = size == selected, onClick = null)
                        Text(
                            text = stringResource(size.labelRes),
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

@get:StringRes
internal val BubbleSize.labelRes: Int
    get() = when (this) {
        BubbleSize.SMALL -> R.string.settings_bubble_size_small
        BubbleSize.MEDIUM -> R.string.settings_bubble_size_medium
        BubbleSize.LARGE -> R.string.settings_bubble_size_large
    }

@Preview(name = "Light", widthDp = 360, heightDp = 640)
@Composable
private fun BubbleSizeDialogPreview() {
    PowerButtonTheme(darkTheme = false) { BubbleSizeDialog(selected = BubbleSize.MEDIUM, onPick = {}, onDismiss = {}) }
}
