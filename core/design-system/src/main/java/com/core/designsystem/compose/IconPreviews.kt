package com.core.designsystem.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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

// The icon set as a screenshot test, so a changed or broken path shows up as an image diff.

private val icons = listOf(
    "Lock" to PowerButtonIcons.Lock,
    "Power" to PowerButtonIcons.Power,
    "VolumeUp" to PowerButtonIcons.VolumeUp,
    "VolumeDown" to PowerButtonIcons.VolumeDown,
    "Mute" to PowerButtonIcons.Mute,
    "Screenshot" to PowerButtonIcons.Screenshot,
    "Settings" to PowerButtonIcons.Settings,
    "Accessibility" to PowerButtonIcons.Accessibility,
    "Check" to PowerButtonIcons.Check,
    "Close" to PowerButtonIcons.Close,
    "More" to PowerButtonIcons.More,
    "Star" to PowerButtonIcons.Star,
    "Shield" to PowerButtonIcons.Shield,
    "Code" to PowerButtonIcons.Code,
    "Vibrate" to PowerButtonIcons.Vibrate,
    "Battery" to PowerButtonIcons.Battery,
    "Restart" to PowerButtonIcons.Restart,
    "Widgets" to PowerButtonIcons.Widgets,
    "Bubble" to PowerButtonIcons.Bubble
)

@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun IconsPreview() {
    PowerButtonTheme {
        Surface(Modifier.fillMaxWidth()) {
            FlowRow(
                modifier = Modifier.padding(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                icons.forEach { (name, icon) ->
                    Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(icon), contentDescription = name)
                        Text(text = name, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
