package com.core.designsystem.compose.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing

/** The Figma "Button/…" components. */
enum class AppButtonStyle { Filled, Tonal, Text }

private val ButtonHeight = 44.dp
private val ButtonPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.smd)

/** A pill button with a text label, in one of the three Figma styles. */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Filled,
    enabled: Boolean = true
) {
    val sized = modifier.heightIn(min = ButtonHeight)
    val label: @Composable () -> Unit = { Text(text = text, style = MaterialTheme.typography.labelLarge) }
    when (style) {
        AppButtonStyle.Filled ->
            Button(onClick = onClick, modifier = sized, enabled = enabled, contentPadding = ButtonPadding) { label() }

        AppButtonStyle.Tonal -> FilledTonalButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            // Figma's tonal button sits on primary container, not Material's default secondary container.
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            contentPadding = ButtonPadding
        ) { label() }

        AppButtonStyle.Text ->
            TextButton(onClick = onClick, modifier = sized, enabled = enabled, contentPadding = ButtonPadding) {
                label()
            }
    }
}

@Composable
private fun AppButtonsSample() {
    Surface {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AppButtonStyle.entries.forEach { style ->
                AppButton(text = style.name, onClick = {}, style = style)
            }
            AppButton(text = "Disabled", onClick = {}, enabled = false)
        }
    }
}

@Preview(name = "Light")
@Composable
private fun AppButtonLightPreview() {
    PowerButtonTheme(darkTheme = false) { AppButtonsSample() }
}

@Preview(name = "Dark")
@Composable
private fun AppButtonDarkPreview() {
    PowerButtonTheme(darkTheme = true) { AppButtonsSample() }
}
