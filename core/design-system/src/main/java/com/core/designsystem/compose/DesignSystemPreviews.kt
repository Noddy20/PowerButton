package com.core.designsystem.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp

// Design-system catalog. These previews are also screenshot tests
// (convention.android.screenshot), so a change to a token shows up as an image diff.

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TypographyPreview() {
    PowerButtonTheme {
        val typography = MaterialTheme.typography
        val styles = listOf(
            "headlineMedium" to typography.headlineMedium,
            "titleLarge" to typography.titleLarge,
            "titleMedium" to typography.titleMedium,
            "bodyLarge" to typography.bodyLarge,
            "bodyMedium" to typography.bodyMedium,
            "bodySmall" to typography.bodySmall,
            "labelLarge" to typography.labelLarge,
            "labelMedium" to typography.labelMedium
        )
        Surface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                styles.forEach { (name, style) ->
                    Text(text = "$name: The quick brown fox", style = style)
                }
            }
        }
    }
}

@Preview(name = "Light", showBackground = true, widthDp = 360)
@Composable
private fun ColorSchemeLightPreview() {
    PowerButtonTheme(darkTheme = false) { ColorSchemeSwatches() }
}

@Preview(name = "Dark", showBackground = true, widthDp = 360)
@Composable
private fun ColorSchemeDarkPreview() {
    PowerButtonTheme(darkTheme = true) { ColorSchemeSwatches() }
}

@Composable
private fun ColorSchemeSwatches() {
    val colors = MaterialTheme.colorScheme
    val swatches = listOf(
        Triple("primary", colors.primary, colors.onPrimary),
        Triple("primaryContainer", colors.primaryContainer, colors.onPrimaryContainer),
        Triple("secondary", colors.secondary, colors.onSecondary),
        Triple("surface", colors.surface, colors.onSurface),
        Triple("surfaceVariant", colors.surfaceVariant, colors.onSurfaceVariant),
        Triple("surfaceContainer", colors.surfaceContainer, colors.onSurface),
        Triple("surfaceContainerHigh", colors.surfaceContainerHigh, colors.onSurface),
        Triple("surfaceContainerHighest", colors.surfaceContainerHighest, colors.onSurface),
        Triple("inverseSurface", colors.inverseSurface, colors.inverseOnSurface),
        Triple("outline", colors.outline, colors.surface)
    )
    Surface(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            swatches.forEach { (name, background, content) -> Swatch(name, background, content) }
        }
    }
}

@Composable
private fun Swatch(name: String, background: Color, content: Color) {
    Text(
        text = name,
        color = content,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(BorderRadius.sm))
            .padding(Spacing.smd)
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SpacingPreview() {
    val sizes = listOf(
        "xxs" to Spacing.xxs,
        "xs" to Spacing.xs,
        "sm" to Spacing.sm,
        "smd" to Spacing.smd,
        "md" to Spacing.md,
        "lg" to Spacing.lg,
        "xl" to Spacing.xl
    )
    PowerButtonTheme {
        Surface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                sizes.forEach { (name, size) -> SpacingRow(name, size) }
            }
        }
    }
}

@Composable
private fun SpacingRow(name: String, size: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Text(text = name, modifier = Modifier.size(width = Spacing.xl, height = Spacing.lg))
        Box(
            Modifier
                .size(size)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(BorderRadius.xs))
        )
    }
}
