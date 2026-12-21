package com.feature.home.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.AppButton
import com.core.designsystem.compose.component.AppButtonStyle
import com.feature.home.presentation.R

private val IconBadgeSize = 48.dp

/**
 * Shown when an action needs the Accessibility service while it's off. "Turn on" leads to the
 * Accessibility disclosure.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ServiceOffSheet(onTurnOnClick: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = modifier) {
        ServiceOffContent(onTurnOnClick = onTurnOnClick, onNotNowClick = onDismiss)
    }
}

@Composable
internal fun ServiceOffContent(onTurnOnClick: () -> Unit, onNotNowClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Box(
            modifier = Modifier
                .size(IconBadgeSize)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(BorderRadius.md)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(PowerButtonIcons.Accessibility),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = stringResource(R.string.home_service_off_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.home_service_off_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            AppButton(
                text = stringResource(R.string.home_service_off_not_now),
                onClick = onNotNowClick,
                style = AppButtonStyle.Text
            )
            AppButton(text = stringResource(R.string.home_service_off_turn_on), onClick = onTurnOnClick)
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun ServiceOffLightPreview() {
    PowerButtonTheme(darkTheme = false) { Surface { ServiceOffContent(onTurnOnClick = {}, onNotNowClick = {}) } }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun ServiceOffDarkPreview() {
    PowerButtonTheme(darkTheme = true) { Surface { ServiceOffContent(onTurnOnClick = {}, onNotNowClick = {}) } }
}
