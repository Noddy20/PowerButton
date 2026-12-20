package com.core.architecture.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * Registers a feature's Navigation 3 entries with the activity's entry provider.
 *
 * Each feature's presentation implementation binds one into a Hilt set:
 * ```
 * @Provides @IntoSet
 * fun settingsEntries(): EntryProviderInstaller = EntryProviderInstaller { navigator ->
 *     entry<SettingsRoute> { SettingsRoute(onBack = navigator::back) }
 * }
 * ```
 * The activity injects `Set<EntryProviderInstaller>` and calls [install] on each inside
 * `entryProvider { }`, so it never depends on another feature's implementation module.
 */
fun interface EntryProviderInstaller {
    fun EntryProviderScope<NavKey>.install(navigator: Navigator)
}
