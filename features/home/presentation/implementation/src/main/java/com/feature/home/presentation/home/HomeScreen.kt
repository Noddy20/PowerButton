package com.feature.home.presentation.home

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.core.ads.AdsController
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.ActionTile
import com.core.ktx.androidktx.store.openStore
import com.feature.actions.domain.model.Action
import com.feature.actions.presentation.iconRes
import com.feature.actions.presentation.labelRes
import com.feature.home.presentation.R

private const val GRID_COLUMNS = 2

private const val PREVIEW_TITLE = "PowerButton"

@Composable
internal fun HomeRoute(
    onOpenAccessibilityDisclosure: () -> Unit,
    onOpenSettings: () -> Unit,
    adsController: AdsController,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.viewStateModel.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val context = LocalContext.current
    val currentOnOpenAccessibilityDisclosure by rememberUpdatedState(onOpenAccessibilityDisclosure)
    val currentOnOpenSettings by rememberUpdatedState(onOpenSettings)
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.OpenAccessibilityDisclosure -> currentOnOpenAccessibilityDisclosure()

                HomeEffect.OpenSettings -> currentOnOpenSettings()

                is HomeEffect.OpenStore -> context.openStore(effect.uri)

                HomeEffect.RequestAddTile -> context.requestAddLockTile { outcome ->
                    viewModel.dispatchEvent(HomeEvent.TileRequestEnded(outcome))
                }

                HomeEffect.RequestPinWidget -> if (!context.requestPinWidget()) {
                    viewModel.dispatchEvent(HomeEvent.WidgetPinUnsupported)
                }

                HomeEffect.ShowTileAdded -> snackbarHostState.showSnackbar(
                    resources.getString(R.string.home_tiles_added)
                )

                HomeEffect.ShowTileAlreadyAdded ->
                    snackbarHostState.showSnackbar(resources.getString(R.string.home_tiles_already_added))

                is HomeEffect.ShowActionFailed -> snackbarHostState.showSnackbar(
                    resources.getString(R.string.home_action_failed, resources.getString(effect.action.labelRes))
                )
            }
        }
    }
    LifecycleStartEffect(viewModel) {
        viewModel.dispatchEvent(HomeEvent.Started)
        onStopOrDispose {}
    }
    val view = LocalView.current
    HomeScreen(
        state = state,
        onEvent = { event ->
            if (event.hasTapHaptic) {
                viewModel.performTapHaptic { view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
            }
            viewModel.dispatchEvent(event)
        },
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        banner = { bannerModifier -> adsController.Banner(bannerModifier) }
    )
    if (state.isServiceOffSheetShown) {
        ServiceOffSheet(
            onTurnOnClick = { viewModel.dispatchEvent(HomeEvent.TurnOnServiceClicked) },
            onDismiss = { viewModel.dispatchEvent(HomeEvent.ServiceOffSheetDismissed) }
        )
    }
    if (state.isTilesHelpShown) {
        TilesHelpDialog(onDismiss = { viewModel.dispatchEvent(HomeEvent.TilesHelpDismissed) })
    }
    if (state.isWidgetHelpShown) {
        WidgetHelpDialog(onDismiss = { viewModel.dispatchEvent(HomeEvent.WidgetHelpDismissed) })
    }
}

/**
 * Home: the title, a hint and the action tiles in two columns. [banner] is the ad slot below the
 * tiles and above the Pro card, given a modifier that keeps it clear of the tiles so a tap meant
 * for one doesn't land on the ad; it's empty in the builds without ads.
 */
@Composable
internal fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    banner: @Composable (Modifier) -> Unit = {}
) {
    Scaffold(modifier = modifier.fillMaxSize(), snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = Spacing.md, top = Spacing.sm, end = Spacing.md, bottom = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.smd)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = Spacing.sm)
                        .semantics { heading() }
                )
                IconButton(onClick = { onEvent(HomeEvent.SettingsClicked) }) {
                    Icon(
                        painter = painterResource(PowerButtonIcons.Settings),
                        contentDescription = stringResource(R.string.home_settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = stringResource(R.string.home_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.isAnalyticsOptInShown) {
                AnalyticsOptInCard(onAnswer = { onEvent(HomeEvent.AnalyticsOptInAnswered(it)) })
            }
            ActionGrid(actions = state.actions, onActionClick = { onEvent(HomeEvent.ActionClicked(it)) })
            if (state.hasShortcuts) {
                ShortcutsSection(isFloatingButtonOn = state.isFloatingButtonOn, onEvent = onEvent)
            }
            banner(Modifier.padding(top = Spacing.md))
            if (state.proStoreUri != null) {
                ProUpsellCard(onGetProClick = { onEvent(HomeEvent.GetProClicked) })
            }
        }
    }
}

@Composable
private fun ActionGrid(actions: List<Action>, onActionClick: (Action) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.smd)) {
        actions.chunked(GRID_COLUMNS).forEach { row ->
            // IntrinsicSize.Min keeps both tiles of a row the height of the taller one.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.smd)
            ) {
                row.forEach { action ->
                    ActionTile(
                        label = stringResource(action.labelRes),
                        icon = action.iconRes,
                        onClick = { onActionClick(action) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                // Keeps a lone last tile at column width.
                repeat(GRID_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Preview(name = "Free", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenFreePreview() {
    PowerButtonTheme(darkTheme = false) {
        HomeScreen(state = HomeState(title = PREVIEW_TITLE, proStoreUri = "market://details?id=pro"), onEvent = {})
    }
}

@Preview(name = "Light", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenLightPreview() {
    PowerButtonTheme(darkTheme = false) { HomeScreen(state = HomeState(title = PREVIEW_TITLE), onEvent = {}) }
}

@Preview(name = "Pro", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenProPreview() {
    PowerButtonTheme(darkTheme = false) {
        HomeScreen(state = HomeState(title = "PowerButton Pro", hasShortcuts = true), onEvent = {})
    }
}

@Preview(name = "Pro, opt-in region", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenOptInPreview() {
    PowerButtonTheme(darkTheme = false) {
        HomeScreen(
            state = HomeState(title = "PowerButton Pro", hasShortcuts = true, isAnalyticsOptInShown = true),
            onEvent = {}
        )
    }
}

@Preview(name = "Dark", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenDarkPreview() {
    PowerButtonTheme(darkTheme = true) { HomeScreen(state = HomeState(title = PREVIEW_TITLE), onEvent = {}) }
}

@Preview(name = "Odd number of actions", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenOddActionsPreview() {
    PowerButtonTheme(darkTheme = false) {
        HomeScreen(
            state = HomeState(
                title = PREVIEW_TITLE,
                actions = listOf(Action.LOCK, Action.VOLUME_UP, Action.SCREENSHOT)
            ),
            onEvent = {
            }
        )
    }
}

@Preview(name = "Short screen with large font", widthDp = 360, heightDp = 560, fontScale = 1.5f)
@Composable
private fun HomeScreenLargeFontPreview() {
    PowerButtonTheme(darkTheme = false) { HomeScreen(state = HomeState(title = PREVIEW_TITLE), onEvent = {}) }
}
