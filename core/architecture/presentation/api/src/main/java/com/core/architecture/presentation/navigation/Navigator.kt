package com.core.architecture.presentation.navigation

import androidx.navigation3.runtime.NavKey

/** Moves around the activity's Navigation 3 back stack. Entries get it from [EntryProviderInstaller]. */
interface Navigator {
    /** Opens [key] on top of the current screen. */
    fun navigate(key: NavKey)

    /** Closes the current screen. Does nothing on the last one, which the system back gesture closes. */
    fun back()

    /** Clears the back stack and shows [key], for example once onboarding is complete. */
    fun replaceAll(key: NavKey)
}
