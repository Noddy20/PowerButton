package com.feature.floatingbutton.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * Whether the floating button is on (`floating_enabled`, off by default). Builds without the
 * floating button bind one that is always off.
 */
interface FloatingButtonSettingsRepository {
    val isEnabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)
}
