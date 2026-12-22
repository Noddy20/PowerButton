package com.feature.floatingbutton.data.bubble

import kotlinx.coroutines.flow.Flow

/** The bubble's top-left corner on screen, in pixels. */
data class BubblePosition(val x: Int, val y: Int)

/** Where the user left the bubble (`bubble_x`, `bubble_y`); null until it's first moved. */
interface BubblePositionRepository {
    val position: Flow<BubblePosition?>

    suspend fun save(position: BubblePosition)
}
