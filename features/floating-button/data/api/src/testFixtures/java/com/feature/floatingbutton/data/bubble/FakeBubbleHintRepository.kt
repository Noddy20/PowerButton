package com.feature.floatingbutton.data.bubble

import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [BubbleHintRepository] where the hint wasn't shown yet. */
class FakeBubbleHintRepository : BubbleHintRepository {
    override val isHintShown = MutableStateFlow(false)

    override suspend fun setHintShown() {
        isHintShown.value = true
    }
}
