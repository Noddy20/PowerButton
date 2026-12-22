package com.feature.settings.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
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
import com.feature.actions.domain.model.Action
import com.feature.actions.presentation.labelRes
import com.feature.settings.presentation.R

/** Picks the actions Home shows. Saving needs at least one ticked. */
@Composable
internal fun ActionsShownDialog(
    selection: Set<Action>,
    onToggle: (Action) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_actions_shown_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.settings_actions_shown_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = Spacing.sm)
                )
                Action.entries.forEach { action ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = action in selection,
                                role = Role.Checkbox,
                                onValueChange = { onToggle(action) }
                            )
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = action in selection, onCheckedChange = null)
                        Text(
                            text = stringResource(action.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = Spacing.md)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = selection.isNotEmpty()) {
                Text(stringResource(R.string.settings_actions_shown_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_actions_shown_cancel)) }
        }
    )
}

@Preview(name = "Light", widthDp = 360, heightDp = 640)
@Composable
private fun ActionsShownDialogPreview() {
    PowerButtonTheme(darkTheme = false) {
        ActionsShownDialog(
            selection = setOf(Action.LOCK, Action.POWER_MENU, Action.SCREENSHOT),
            onToggle = {},
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "Nothing ticked", widthDp = 360, heightDp = 640)
@Composable
private fun ActionsShownDialogEmptyPreview() {
    PowerButtonTheme(darkTheme = true) {
        ActionsShownDialog(selection = emptySet(), onToggle = {}, onConfirm = {}, onDismiss = {})
    }
}
