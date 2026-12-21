package com.feature.floatingbutton.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * Whether the floating button is on (`floating_enabled`, off by default), and whether the user
 * hid the bubble with a long-press until the app is next opened (`bubble_hidden`). Builds without
 * the floating button bind one that is always off.
 */
interface FloatingButtonSettingsRepository {
    val isEnabled: Flow<Boolean>

    val isBubbleHidden: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)

    suspend fun setBubbleHidden(hidden: Boolean)
}
