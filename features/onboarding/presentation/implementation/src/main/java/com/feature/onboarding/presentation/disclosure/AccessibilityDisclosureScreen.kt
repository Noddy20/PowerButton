package com.feature.onboarding.presentation.disclosure

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.AppButton
import com.core.designsystem.compose.component.AppButtonStyle
import com.feature.onboarding.presentation.R

private val BadgeSize = 56.dp
private val BadgeRadius = 20.dp

private val willItems = listOf(
    R.string.onboarding_disclosure_will_lock,
    R.string.onboarding_disclosure_will_power_menu,
    R.string.onboarding_disclosure_will_screenshot
)

private val neverItems = listOf(
    R.string.onboarding_disclosure_never_read_screen,
    R.string.onboarding_disclosure_never_collect_typing,
    R.string.onboarding_disclosure_never_act_alone
)

/** The Accessibility disclosure with its ViewModel. [onFinish] runs once onboarding is complete. */
@Composable
internal fun AccessibilityDisclosureRoute(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccessibilityDisclosureViewModel = hiltViewModel()
) {
    val state by viewModel.viewStateModel.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnFinish by rememberUpdatedState(onFinish)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AccessibilityDisclosureEffect.OpenAccessibilitySettings -> context.openAccessibilitySettings()
                AccessibilityDisclosureEffect.OpenAppInfo -> context.openAppInfo()
                AccessibilityDisclosureEffect.Finished -> currentOnFinish()
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.dispatchEvent(AccessibilityDisclosureEvent.Resumed)
    }

    AccessibilityDisclosureScreen(
        state = state,
        onEvent = viewModel::dispatchEvent,
        modifier = modifier
    )

    if (state.isRestrictedSettingsHelpShown) {
        RestrictedSettingsHelpSheet(
            onOpenAppInfoClick = { viewModel.dispatchEvent(AccessibilityDisclosureEvent.OpenAppInfoClicked) },
            onDismiss = { viewModel.dispatchEvent(AccessibilityDisclosureEvent.RestrictedSettingsHelpDismissed) }
        )
    }
}

/**
 * The prominent disclosure Play's AccessibilityService policy asks for: what the service does
 * and never does, then an explicit "Agree and continue". After consent the button reopens the
 * settings, for users who come back without turning the service on, and where Android 13+ may
 * block the service, "Can't turn it on?" opens [RestrictedSettingsHelpSheet].
 */
@Composable
internal fun AccessibilityDisclosureScreen(
    state: AccessibilityDisclosureState,
    onEvent: (AccessibilityDisclosureEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            DisclosureContent(
                onRestrictedSettingsHelpClick = if (state.showsRestrictedSettingsHelpButton) {
                    { onEvent(AccessibilityDisclosureEvent.RestrictedSettingsHelpClicked) }
                } else {
                    null
                },
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppButton(
                    text = stringResource(R.string.onboarding_disclosure_not_now),
                    onClick = { onEvent(AccessibilityDisclosureEvent.NotNowClicked) },
                    style = AppButtonStyle.Text
                )
                AppButton(
                    text = stringResource(
                        if (state.hasAgreed) {
                            R.string.onboarding_disclosure_open_settings
                        } else {
                            R.string.onboarding_disclosure_agree
                        }
                    ),
                    onClick = { onEvent(AccessibilityDisclosureEvent.AgreeClicked) }
                )
            }
        }
    }
}

@Composable
private fun DisclosureContent(onRestrictedSettingsHelpClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.smd)) {
        Box(
            modifier = Modifier
                .padding(top = Spacing.md)
                .size(BadgeSize)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(BadgeRadius)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(PowerButtonIcons.Accessibility),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = stringResource(R.string.onboarding_disclosure_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.onboarding_disclosure_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        DisclosureCard(
            title = R.string.onboarding_disclosure_will_title,
            items = willItems,
            icon = PowerButtonIcons.Check,
            iconTint = MaterialTheme.colorScheme.primary
        )
        DisclosureCard(
            title = R.string.onboarding_disclosure_never_title,
            items = neverItems,
            icon = PowerButtonIcons.Close,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.onboarding_disclosure_turn_off),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (onRestrictedSettingsHelpClick != null) {
            AppButton(
                text = stringResource(R.string.onboarding_restricted_help_button),
                onClick = onRestrictedSettingsHelpClick,
                style = AppButtonStyle.Text,
                // Lines the label up with the text above; the button pads its label by Spacing.lg.
                modifier = Modifier.offset(x = -Spacing.lg)
            )
        }
    }
}

@Composable
private fun DisclosureCard(
    @StringRes title: Int,
    items: List<Int>,
    @DrawableRes icon: Int,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(BorderRadius.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.smd),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        items.forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.smd)) {
                Icon(painter = painterResource(icon), contentDescription = null, tint = iconTint)
                Text(
                    text = stringResource(item),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun Context.openAccessibilitySettings() {
    try {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        // Some OEM builds hide the Accessibility screen behind the main settings.
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

private fun Context.openAppInfo() {
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
}

@Preview(name = "Light", widthDp = 360, heightDp = 800)
@Composable
private fun AccessibilityDisclosureLightPreview() {
    PowerButtonTheme(darkTheme = false) {
        AccessibilityDisclosureScreen(state = AccessibilityDisclosureState(), onEvent = {})
    }
}

@Preview(name = "Dark", widthDp = 360, heightDp = 800)
@Composable
private fun AccessibilityDisclosureDarkPreview() {
    PowerButtonTheme(darkTheme = true) {
        AccessibilityDisclosureScreen(state = AccessibilityDisclosureState(), onEvent = {})
    }
}

@Preview(name = "After consent", widthDp = 360, heightDp = 800)
@Composable
private fun AccessibilityDisclosureAgreedPreview() {
    PowerButtonTheme {
        AccessibilityDisclosureScreen(state = AccessibilityDisclosureState(hasAgreed = true), onEvent = {})
    }
}

@Preview(name = "After consent, restricted settings help", widthDp = 360, heightDp = 800)
@Composable
private fun AccessibilityDisclosureRestrictedPreview() {
    PowerButtonTheme {
        AccessibilityDisclosureScreen(
            state = AccessibilityDisclosureState(hasAgreed = true, offersRestrictedSettingsHelp = true),
            onEvent = {}
        )
    }
}

@Preview(name = "Short screen, large font", widthDp = 360, heightDp = 560, fontScale = 1.5f)
@Composable
private fun AccessibilityDisclosureCompactPreview() {
    PowerButtonTheme { AccessibilityDisclosureScreen(state = AccessibilityDisclosureState(), onEvent = {}) }
}
