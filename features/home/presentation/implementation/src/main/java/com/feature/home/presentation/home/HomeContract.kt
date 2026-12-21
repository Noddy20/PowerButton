package com.feature.home.presentation.home

import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel
import com.feature.actions.domain.model.Action

/**
 * @property title the edition name for the top app bar: "PowerButton" or "PowerButton Pro".
 * Empty only until the ViewModel sets it in init.
 * @property actions the action tiles, in grid order. All six until the Settings "Actions shown"
 * picker (T30, T32) filters them.
 * @property isServiceEnabled whether actions that need the Accessibility service can run.
 * @property proStoreUri the Pro app's store link; the free build shows the upsell card for it.
 * @property hasShortcuts whether this build has the floating button, tiles and widget (playPaid,
 * fdroid), which shows the Shortcuts section.
 * @property isFloatingButtonOn the floating button switch. Always off until T43 connects it.
 * @property isServiceOffSheetShown whether the sheet that leads to the disclosure (02) is open,
 * after an action needed the service while it was off.
 */
internal data class HomeState(
    val title: String = "",
    val actions: List<Action> = Action.entries,
    val isServiceEnabled: Boolean = false,
    val proStoreUri: String? = null,
    val hasShortcuts: Boolean = false,
    val isFloatingButtonOn: Boolean = false,
    val isServiceOffSheetShown: Boolean = false
) : ViewStateModel

internal sealed interface HomeEvent : Event {
    data class ActionClicked(val action: Action) : HomeEvent

    data object TurnOnServiceClicked : HomeEvent

    data object ServiceOffSheetDismissed : HomeEvent

    data object GetProClicked : HomeEvent

    /** Shows or hides the floating button; T43 connects it. */
    data class FloatingButtonToggled(val isOn: Boolean) : HomeEvent

    /** Adds the Quick Settings tiles; T48 handles it. */
    data object AddTilesClicked : HomeEvent

    /** Pins the widget; T51 handles it. */
    data object AddWidgetClicked : HomeEvent
}

internal sealed interface HomeEffect : Effect {
    data object OpenAccessibilityDisclosure : HomeEffect

    data class ShowActionFailed(val action: Action) : HomeEffect

    data class OpenStore(val uri: String) : HomeEffect
}
