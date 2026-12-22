package com.feature.floatingbutton.presentation.overlay

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

/**
 * A ComposeView outside an activity has no lifecycle or saved state owner, so the overlay brings
 * its own: resumed while the window is shown, destroyed when it's removed.
 */
internal class OverlayLifecycleOwner : SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = registry

    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onShow() {
        if (registry.currentState == Lifecycle.State.INITIALIZED) savedStateController.performRestore(null)
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun onHide() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}
