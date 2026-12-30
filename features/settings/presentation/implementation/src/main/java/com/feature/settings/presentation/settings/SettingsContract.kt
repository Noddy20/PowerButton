package com.feature.settings.presentation.settings

import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ScreenshotDelay
import com.feature.floatingbutton.data.bubble.BubbleSize

/**
 * @property shownActions the actions Home shows, for the "Actions shown" summary.
 * @property hasShortcuts whether this build has the floating button, which shows its section.
 * @property proStoreUri the Pro app's store link; the free build shows a locked floating button
 * section with "Get Pro" for it.
 * @property isFloatingButtonOn the floating button switch.
 * @property bubbleSize the floating button's size.
 * @property isBubbleSizePickerShown whether the size picker is open.
 * @property isStartOnBootOn whether the floating button comes back after a restart. On by default.
 * @property isHapticsEnabled whether taps vibrate.
 * @property screenshotDelay how long a screenshot waits after its button is tapped.
 * @property isScreenshotDelayPickerShown whether the screenshot delay picker is open.
 * @property actionsPickerSelection the ticked actions while the "Actions shown" picker is open, or
 * null when it's closed.
 * @property isBatteryHelpShown whether the battery optimisation help dialog is open.
 * @property isPrivacyOptionsShown whether the user's region lets them change their ad consent,
 * which shows the "Privacy options" row.
 * @property hasAnalyticsSwitch whether the user decides about usage and crash data in this app.
 * @property isAnalyticsOn the "Share usage & crash data" switch.
 */
internal data class SettingsState(
    val shownActions: List<Action> = Action.entries,
    val hasShortcuts: Boolean = false,
    val proStoreUri: String? = null,
    val isFloatingButtonOn: Boolean = false,
    val bubbleSize: BubbleSize = BubbleSize.MEDIUM,
    val isBubbleSizePickerShown: Boolean = false,
    val isStartOnBootOn: Boolean = true,
    val isHapticsEnabled: Boolean = true,
    val screenshotDelay: ScreenshotDelay = ScreenshotDelay.OFF,
    val isScreenshotDelayPickerShown: Boolean = false,
    val actionsPickerSelection: Set<Action>? = null,
    val isBatteryHelpShown: Boolean = false,
    val isPrivacyOptionsShown: Boolean = false,
    val hasAnalyticsSwitch: Boolean = false,
    val isAnalyticsOn: Boolean = false
) : ViewStateModel

internal sealed interface SettingsEvent : Event {
    data object ActionsShownClicked : SettingsEvent

    data object GetProClicked : SettingsEvent

    data class PickerActionToggled(val action: Action) : SettingsEvent

    data object PickerSaved : SettingsEvent

    data object PickerDismissed : SettingsEvent

    data class FloatingButtonToggled(val isOn: Boolean) : SettingsEvent

    data object BubbleSizeClicked : SettingsEvent

    data class BubbleSizePicked(val size: BubbleSize) : SettingsEvent

    data object BubbleSizePickerDismissed : SettingsEvent

    data class StartOnBootToggled(val isOn: Boolean) : SettingsEvent

    data class HapticsToggled(val isOn: Boolean) : SettingsEvent

    data object ScreenshotDelayClicked : SettingsEvent

    data class ScreenshotDelayPicked(val delay: ScreenshotDelay) : SettingsEvent

    data object ScreenshotDelayPickerDismissed : SettingsEvent

    data object BatteryFixClicked : SettingsEvent

    data object BatterySettingsClicked : SettingsEvent

    data object BatteryStepsClicked : SettingsEvent

    data object BatteryHelpDismissed : SettingsEvent

    data object SourceCodeClicked : SettingsEvent

    data object PrivacyClicked : SettingsEvent

    data object PrivacyOptionsClicked : SettingsEvent

    data class AnalyticsToggled(val isOn: Boolean) : SettingsEvent
}

internal sealed interface SettingsEffect : Effect {
    data object OpenBatteryOptimizationSettings : SettingsEffect

    /** dontkillmyapp.com's steps for this phone's manufacturer. */
    data object OpenManufacturerBatterySteps : SettingsEffect

    data class OpenUrl(val url: String) : SettingsEffect

    data class OpenStore(val uri: String) : SettingsEffect

    /** The ad consent form, to change the earlier choice. */
    data object ShowPrivacyOptions : SettingsEffect
}
