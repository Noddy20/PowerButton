package com.feature.onboarding.presentation.disclosure

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.AppButton
import com.core.designsystem.compose.component.AppButtonStyle
import com.feature.onboarding.presentation.R

private val StepNumberSize = 24.dp

private val steps = listOf(
    R.string.onboarding_restricted_help_step_try,
    R.string.onboarding_restricted_help_step_allow,
    R.string.onboarding_restricted_help_step_turn_on
)

/** How to allow Android 13+ restricted settings, so the Accessibility service can be turned on. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RestrictedSettingsHelpSheet(
    onOpenAppInfoClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = modifier) {
        RestrictedSettingsHelpContent(onOpenAppInfoClick = onOpenAppInfoClick, onCloseClick = onDismiss)
    }
}

@Composable
internal fun RestrictedSettingsHelpContent(
    onOpenAppInfoClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            text = stringResource(R.string.onboarding_restricted_help_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.onboarding_restricted_help_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        steps.forEachIndexed { index, step -> Step(number = index + 1, text = stringResource(step)) }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            AppButton(
                text = stringResource(R.string.onboarding_restricted_help_close),
                onClick = onCloseClick,
                style = AppButtonStyle.Text
            )
            AppButton(
                text = stringResource(R.string.onboarding_restricted_help_open_app_info),
                onClick = onOpenAppInfoClick
            )
        }
    }
}

@Composable
private fun Step(number: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.smd)) {
        Box(
            modifier = Modifier
                .size(StepNumberSize)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun RestrictedSettingsHelpLightPreview() {
    PowerButtonTheme(darkTheme = false) {
        Surface { RestrictedSettingsHelpContent(onOpenAppInfoClick = {}, onCloseClick = {}) }
    }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun RestrictedSettingsHelpDarkPreview() {
    PowerButtonTheme(darkTheme = true) {
        Surface { RestrictedSettingsHelpContent(onOpenAppInfoClick = {}, onCloseClick = {}) }
    }
}
