package com.feature.settings.presentation.settings

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.core.ads.AdsController
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.ButtonListItem
import com.core.designsystem.compose.component.NavigationListItem
import com.core.designsystem.compose.component.SectionHeader
import com.core.designsystem.compose.component.SwitchListItem
import com.core.ktx.androidktx.store.openStore
import com.feature.actions.domain.model.Action
import com.feature.actions.presentation.labelRes
import com.feature.settings.presentation.R

@Composable
internal fun SettingsRoute(
    adsController: AdsController,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.viewStateModel.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SettingsEffect.OpenBatteryOptimizationSettings -> context.openBatteryOptimizationSettings()
                SettingsEffect.OpenManufacturerBatterySteps -> context.openUrl(dontKillMyAppUrl(Build.MANUFACTURER))
                is SettingsEffect.OpenUrl -> context.openUrl(effect.url)
                is SettingsEffect.OpenStore -> context.openStore(effect.uri)
                SettingsEffect.ShowPrivacyOptions -> activity?.let(adsController::showPrivacyOptions)
            }
        }
    }
    SettingsScreen(state = state, onEvent = viewModel::dispatchEvent, modifier = modifier)
    state.actionsPickerSelection?.let { selection ->
        ActionsShownDialog(
            selection = selection,
            onToggle = { viewModel.dispatchEvent(SettingsEvent.PickerActionToggled(it)) },
            onConfirm = { viewModel.dispatchEvent(SettingsEvent.PickerSaved) },
            onDismiss = { viewModel.dispatchEvent(SettingsEvent.PickerDismissed) }
        )
    }
    if (state.isBubbleSizePickerShown) {
        BubbleSizeDialog(
            selected = state.bubbleSize,
            onPick = { viewModel.dispatchEvent(SettingsEvent.BubbleSizePicked(it)) },
            onDismiss = { viewModel.dispatchEvent(SettingsEvent.BubbleSizePickerDismissed) }
        )
    }
    if (state.isScreenshotDelayPickerShown) {
        ScreenshotDelayDialog(
            selected = state.screenshotDelay,
            onPick = { viewModel.dispatchEvent(SettingsEvent.ScreenshotDelayPicked(it)) },
            onDismiss = { viewModel.dispatchEvent(SettingsEvent.ScreenshotDelayPickerDismissed) }
        )
    }
    if (state.isBatteryHelpShown) {
        BatteryHelpDialog(
            onOpenSettings = { viewModel.dispatchEvent(SettingsEvent.BatterySettingsClicked) },
            onOpenSteps = { viewModel.dispatchEvent(SettingsEvent.BatteryStepsClicked) },
            onDismiss = { viewModel.dispatchEvent(SettingsEvent.BatteryHelpDismissed) }
        )
    }
}

/** Settings: the actions shown, the floating button, feedback, reliability and about rows. */
@Composable
internal fun SettingsScreen(state: SettingsState, onEvent: (SettingsEvent) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(horizontal = Spacing.md, vertical = Spacing.smd)
                    .semantics { heading() }
            )

            SectionHeader(text = stringResource(R.string.settings_section_actions))
            NavigationListItem(
                title = stringResource(R.string.settings_actions_shown_title),
                summary = state.shownActions.map { stringResource(it.labelRes) }.joinToString(),
                icon = PowerButtonIcons.Lock,
                onClick = { onEvent(SettingsEvent.ActionsShownClicked) }
            )
            NavigationListItem(
                title = stringResource(R.string.settings_screenshot_delay_title),
                summary = screenshotDelayLabel(state.screenshotDelay),
                icon = PowerButtonIcons.Screenshot,
                onClick = { onEvent(SettingsEvent.ScreenshotDelayClicked) }
            )

            if (state.hasShortcuts) {
                SectionHeader(text = stringResource(R.string.settings_section_floating))
                SwitchListItem(
                    title = stringResource(R.string.settings_floating_title),
                    summary = stringResource(R.string.settings_floating_summary),
                    icon = PowerButtonIcons.Bubble,
                    checked = state.isFloatingButtonOn,
                    onCheckedChange = { onEvent(SettingsEvent.FloatingButtonToggled(it)) }
                )
                NavigationListItem(
                    title = stringResource(R.string.settings_bubble_size_title),
                    summary = stringResource(state.bubbleSize.labelRes),
                    icon = PowerButtonIcons.Bubble,
                    onClick = { onEvent(SettingsEvent.BubbleSizeClicked) }
                )
                SwitchListItem(
                    title = stringResource(R.string.settings_start_on_boot_title),
                    summary = stringResource(R.string.settings_start_on_boot_summary),
                    icon = PowerButtonIcons.Restart,
                    checked = state.isStartOnBootOn,
                    onCheckedChange = { onEvent(SettingsEvent.StartOnBootToggled(it)) }
                )
            } else if (state.proStoreUri != null) {
                SectionHeader(text = stringResource(R.string.settings_section_floating_locked))
                ButtonListItem(
                    title = stringResource(R.string.settings_floating_title),
                    summary = stringResource(R.string.settings_floating_locked_summary),
                    icon = PowerButtonIcons.Bubble,
                    buttonText = stringResource(R.string.settings_get_pro),
                    onButtonClick = { onEvent(SettingsEvent.GetProClicked) }
                )
            }

            SectionHeader(text = stringResource(R.string.settings_section_feedback))
            SwitchListItem(
                title = stringResource(R.string.settings_haptics_title),
                summary = stringResource(R.string.settings_haptics_summary),
                icon = PowerButtonIcons.Vibrate,
                checked = state.isHapticsEnabled,
                onCheckedChange = { onEvent(SettingsEvent.HapticsToggled(it)) }
            )

            SectionHeader(text = stringResource(R.string.settings_section_reliability))
            ButtonListItem(
                title = stringResource(R.string.settings_battery_title),
                summary = stringResource(R.string.settings_battery_summary),
                icon = PowerButtonIcons.Battery,
                buttonText = stringResource(R.string.settings_battery_fix),
                onButtonClick = { onEvent(SettingsEvent.BatteryFixClicked) }
            )

            SectionHeader(text = stringResource(R.string.settings_section_about))
            NavigationListItem(
                title = stringResource(R.string.settings_source_code_title),
                summary = stringResource(R.string.settings_source_code_summary),
                icon = PowerButtonIcons.Code,
                onClick = { onEvent(SettingsEvent.SourceCodeClicked) }
            )
            NavigationListItem(
                title = stringResource(R.string.settings_privacy_title),
                summary = stringResource(R.string.settings_privacy_summary),
                icon = PowerButtonIcons.Shield,
                onClick = { onEvent(SettingsEvent.PrivacyClicked) }
            )
            if (state.hasAnalyticsSwitch) {
                SwitchListItem(
                    title = stringResource(R.string.settings_analytics_title),
                    summary = stringResource(R.string.settings_analytics_summary),
                    icon = PowerButtonIcons.Shield,
                    checked = state.isAnalyticsOn,
                    onCheckedChange = { onEvent(SettingsEvent.AnalyticsToggled(it)) }
                )
            }
            if (state.isPrivacyOptionsShown) {
                NavigationListItem(
                    title = stringResource(R.string.settings_privacy_options_title),
                    summary = stringResource(R.string.settings_privacy_options_summary),
                    icon = PowerButtonIcons.Shield,
                    onClick = { onEvent(SettingsEvent.PrivacyOptionsClicked) }
                )
            }
        }
    }
}

private val PREVIEW_PRO = SettingsState(
    shownActions = listOf(Action.LOCK, Action.POWER_MENU, Action.VOLUME_UP, Action.SCREENSHOT),
    hasShortcuts = true,
    isFloatingButtonOn = true,
    hasAnalyticsSwitch = true,
    isAnalyticsOn = true
)

@Preview(name = "Pro", widthDp = 360, heightDp = 800)
@Composable
private fun SettingsScreenProPreview() {
    PowerButtonTheme(darkTheme = false) { SettingsScreen(state = PREVIEW_PRO, onEvent = {}) }
}

@Preview(name = "Free", widthDp = 360, heightDp = 800)
@Composable
private fun SettingsScreenFreePreview() {
    PowerButtonTheme(darkTheme = false) {
        // A free user in a region where the ad consent can be changed later.
        SettingsScreen(
            state = SettingsState(proStoreUri = "market://details?id=pro", isPrivacyOptionsShown = true),
            onEvent = {}
        )
    }
}

@Preview(name = "Dark", widthDp = 360, heightDp = 800)
@Composable
private fun SettingsScreenDarkPreview() {
    PowerButtonTheme(darkTheme = true) { SettingsScreen(state = PREVIEW_PRO, onEvent = {}) }
}
