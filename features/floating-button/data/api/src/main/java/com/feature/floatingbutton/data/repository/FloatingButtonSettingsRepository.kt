package com.feature.floatingbutton.data.repository

import com.feature.floatingbutton.data.bubble.BubbleSize
import kotlinx.coroutines.flow.Flow

/**
 * Whether the floating button is on (`floating_enabled`, off by default), and whether the user
 * hid the bubble with a long-press until the app is next opened (`bubble_hidden`), and the bubble's
 * size (`bubble_size`, Medium by default), and whether it comes back after a restart
 * (`start_on_boot`, on by default). Builds without
 * the floating button bind one that is always off.
 */
interface FloatingButtonSettingsRepository {
    val isEnabled: Flow<Boolean>

    val isBubbleHidden: Flow<Boolean>

    val bubbleSize: Flow<BubbleSize>

    val isStartOnBoot: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)

    suspend fun setBubbleHidden(hidden: Boolean)

    suspend fun setBubbleSize(size: BubbleSize)

    suspend fun setStartOnBoot(enabled: Boolean)
}
