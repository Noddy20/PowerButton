package com.feature.onboarding.presentation.welcome

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core.analytics.Analytics
import com.core.analytics.AnalyticsEvent
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.AppButton
import com.feature.onboarding.presentation.R

private val HeroBadgeSize = 96.dp
private val HeroIconSize = 48.dp

private val features = listOf(
    R.string.onboarding_welcome_feature_no_root,
    R.string.onboarding_welcome_feature_android_version,
    R.string.onboarding_welcome_feature_open_source
)

/** The welcome screen, logging the start of onboarding once and the step when it's done. */
@Composable
internal fun WelcomeRoute(analytics: Analytics, onGetStartedClick: () -> Unit, modifier: Modifier = Modifier) {
    // Saved, so a rotation or process death doesn't log the start again.
    var hasLoggedStart by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasLoggedStart) {
            hasLoggedStart = true
            analytics.log(AnalyticsEvent.OnboardingStarted)
        }
    }
    WelcomeScreen(
        onGetStartedClick = {
            analytics.log(AnalyticsEvent.OnboardingStepCompleted(STEP_WELCOME))
            onGetStartedClick()
        },
        modifier = modifier
    )
}

private const val STEP_WELCOME = "welcome"

/**
 * Onboarding's Welcome screen: what the app does, then "Get started" to the Accessibility
 * disclosure. The content is centred and scrolls on short screens; the button stays at the bottom.
 */
@Composable
internal fun WelcomeScreen(onGetStartedClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                WelcomeContent(Modifier.verticalScroll(rememberScrollState()))
            }
            AppButton(
                text = stringResource(R.string.onboarding_welcome_get_started),
                onClick = onGetStartedClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun WelcomeContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Box(
            modifier = Modifier
                .size(HeroBadgeSize)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(BorderRadius.xl)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(PowerButtonIcons.Power),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(HeroIconSize)
            )
        }
        Text(
            text = stringResource(R.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(
            modifier = Modifier.padding(top = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.smd)
        ) {
            features.forEach { FeatureRow(it) }
        }
    }
}

@Composable
private fun FeatureRow(@StringRes text: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.smd)) {
        Icon(
            painter = painterResource(PowerButtonIcons.Check),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(name = "Light", widthDp = 360, heightDp = 800)
@Composable
private fun WelcomeScreenLightPreview() {
    PowerButtonTheme(darkTheme = false) { WelcomeScreen(onGetStartedClick = {}) }
}

@Preview(name = "Dark", widthDp = 360, heightDp = 800)
@Composable
private fun WelcomeScreenDarkPreview() {
    PowerButtonTheme(darkTheme = true) { WelcomeScreen(onGetStartedClick = {}) }
}

@Preview(name = "Short screen, large font", widthDp = 360, heightDp = 560, fontScale = 1.5f)
@Composable
private fun WelcomeScreenCompactPreview() {
    PowerButtonTheme { WelcomeScreen(onGetStartedClick = {}) }
}
