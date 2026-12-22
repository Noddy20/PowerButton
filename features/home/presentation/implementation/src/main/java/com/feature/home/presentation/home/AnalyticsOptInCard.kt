package com.feature.home.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.AppButton
import com.core.designsystem.compose.component.AppButtonStyle
import com.feature.home.presentation.R

/** Asks once, where the law needs an opt-in, whether to share usage and crash data. */
@Composable
internal fun AnalyticsOptInCard(onAnswer: (allow: Boolean) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BorderRadius.lg),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.smd),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painter = painterResource(PowerButtonIcons.Shield), contentDescription = null)
                Text(
                    text = stringResource(R.string.home_analytics_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Text(
                text = stringResource(R.string.home_analytics_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End)
            ) {
                AppButton(
                    text = stringResource(R.string.home_analytics_decline),
                    onClick = { onAnswer(false) },
                    style = AppButtonStyle.Text
                )
                AppButton(text = stringResource(R.string.home_analytics_allow), onClick = { onAnswer(true) })
            }
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun AnalyticsOptInCardLightPreview() {
    PowerButtonTheme(darkTheme = false) {
        Surface { AnalyticsOptInCard(onAnswer = {}, modifier = Modifier.padding(Spacing.md)) }
    }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun AnalyticsOptInCardDarkPreview() {
    PowerButtonTheme(darkTheme = true) {
        Surface { AnalyticsOptInCard(onAnswer = {}, modifier = Modifier.padding(Spacing.md)) }
    }
}
