package com.feature.home.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.ButtonListItem
import com.core.designsystem.compose.component.SwitchListItem
import com.feature.home.presentation.R

/**
 * Home's Shortcuts section in the builds that have shortcuts (Figma 04): the floating button
 * switch and the "Add" rows for Quick Settings tiles and the widget.
 */
@Composable
internal fun ShortcutsSection(
    isFloatingButtonOn: Boolean,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.smd)) {
        Text(
            text = stringResource(R.string.home_shortcuts_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(BorderRadius.md),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column {
                SwitchListItem(
                    title = stringResource(R.string.home_shortcuts_floating_title),
                    summary = stringResource(R.string.home_shortcuts_floating_summary),
                    icon = PowerButtonIcons.Bubble,
                    checked = isFloatingButtonOn,
                    onCheckedChange = { onEvent(HomeEvent.FloatingButtonToggled(it)) }
                )
                ButtonListItem(
                    title = stringResource(R.string.home_shortcuts_tiles_title),
                    summary = stringResource(R.string.home_shortcuts_tiles_summary),
                    icon = PowerButtonIcons.Widgets,
                    buttonText = stringResource(R.string.home_shortcuts_add),
                    onButtonClick = { onEvent(HomeEvent.AddTilesClicked) }
                )
                ButtonListItem(
                    title = stringResource(R.string.home_shortcuts_widget_title),
                    summary = stringResource(R.string.home_shortcuts_widget_summary),
                    icon = PowerButtonIcons.Widgets,
                    buttonText = stringResource(R.string.home_shortcuts_add),
                    onButtonClick = { onEvent(HomeEvent.AddWidgetClicked) }
                )
            }
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun ShortcutsSectionLightPreview() {
    PowerButtonTheme(darkTheme = false) {
        Surface { ShortcutsSection(isFloatingButtonOn = true, onEvent = {}, modifier = Modifier.padding(Spacing.md)) }
    }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun ShortcutsSectionDarkPreview() {
    PowerButtonTheme(darkTheme = true) {
        Surface { ShortcutsSection(isFloatingButtonOn = false, onEvent = {}, modifier = Modifier.padding(Spacing.md)) }
    }
}
