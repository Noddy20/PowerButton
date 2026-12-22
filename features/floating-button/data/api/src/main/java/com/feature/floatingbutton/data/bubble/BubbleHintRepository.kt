package com.feature.floatingbutton.data.bubble

import kotlinx.coroutines.flow.Flow

/** Whether the one-time "Tap to open · Drag to move" hint was shown (`bubble_hint_shown`). */
interface BubbleHintRepository {
    val isHintShown: Flow<Boolean>

    suspend fun setHintShown()
}
