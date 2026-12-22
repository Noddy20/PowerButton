package com.feature.home.presentation.home

import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel
import com.feature.actions.domain.model.Action

/**
 * @property title the edition name for the top app bar: "PowerButton" or "PowerButton Pro".
 * Empty only until the ViewModel sets it in init.
 * @property actions the action tiles, in grid order: the ones picked in Settings, all of them by
 * default.
 * @property isServiceEnabled whether actions that need the Accessibility service can run.
 * @property proStoreUri the Pro app's store link; the free build shows the upsell card for it.
 * @property hasShortcuts whether this build has the floating button, tiles and widget (playPaid,
 * fdroid), which shows the Shortcuts section.
 * @property isFloatingButtonOn the floating button switch.
 * @property isTilesHelpShown whether the steps to add the tiles by hand are open.
 * @property isWidgetHelpShown whether the steps to add the widget by hand are open.
 * @property isAnalyticsOptInShown whether the card asking to share usage and crash data shows.
 * @property isServiceOffSheetShown whether the sheet that leads to the Accessibility disclosure
 * is open,
 * after an action needed the service while it was off.
 */
internal data class HomeState(
    val title: String = "",
    val actions: List<Action> = Action.entries,
    val isServiceEnabled: Boolean = false,
    val proStoreUri: String? = null,
    val hasShortcuts: Boolean = false,
    val isFloatingButtonOn: Boolean = false,
    val isServiceOffSheetShown: Boolean = false,
    val isTilesHelpShown: Boolean = false,
    val isWidgetHelpShown: Boolean = false,
    val isAnalyticsOptInShown: Boolean = false
) : ViewStateModel

internal sealed interface HomeEvent : Event {
    data class ActionClicked(val action: Action) : HomeEvent

    data object TurnOnServiceClicked : HomeEvent

    data object ServiceOffSheetDismissed : HomeEvent

    data object GetProClicked : HomeEvent

    data object SettingsClicked : HomeEvent

    /** Home came to the foreground: the app was opened. */
    data object Started : HomeEvent

    /** Shows or hides the floating button. */
    data class FloatingButtonToggled(val isOn: Boolean) : HomeEvent

    /** Asks the system to add the Lock tile. */
    data object AddTilesClicked : HomeEvent

    /** How the request to add the Lock tile ended. */
    data class TileRequestEnded(val outcome: TileRequestOutcome) : HomeEvent

    data object TilesHelpDismissed : HomeEvent

    /** Asks the launcher to pin the widget. */
    data object AddWidgetClicked : HomeEvent

    /** The launcher can't pin widgets. */
    data object WidgetPinUnsupported : HomeEvent

    data object WidgetHelpDismissed : HomeEvent

    /** The opt-in card's answer: "Allow" or "No thanks". */
    data class AnalyticsOptInAnswered(val allow: Boolean) : HomeEvent
}

/** A tile tap confirms the press with a haptic; other events don't. */
internal val HomeEvent.hasTapHaptic: Boolean get() = this is HomeEvent.ActionClicked

internal sealed interface HomeEffect : Effect {
    data object OpenAccessibilityDisclosure : HomeEffect

    data object OpenSettings : HomeEffect

    data class ShowActionFailed(val action: Action) : HomeEffect

    data class OpenStore(val uri: String) : HomeEffect

    data object RequestAddTile : HomeEffect

    data object RequestPinWidget : HomeEffect

    data object ShowTileAdded : HomeEffect

    data object ShowTileAlreadyAdded : HomeEffect
}
