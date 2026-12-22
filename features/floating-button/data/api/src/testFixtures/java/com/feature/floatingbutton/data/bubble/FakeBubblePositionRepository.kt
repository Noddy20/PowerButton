package com.feature.floatingbutton.data.bubble

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [BubblePositionRepository] with nothing saved at first. */
class FakeBubblePositionRepository : BubblePositionRepository {
    override val position = MutableStateFlow<BubblePosition?>(null)

    override suspend fun save(position: BubblePosition) {
        this.position.value = position
    }
}
