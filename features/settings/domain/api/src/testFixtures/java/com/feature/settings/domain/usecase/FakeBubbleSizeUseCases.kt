package com.feature.settings.domain.usecase

import com.feature.floatingbutton.data.bubble.BubbleSize
import kotlinx.coroutines.flow.MutableStateFlow

/** Emits [size]; Medium at first. */
class FakeObserveBubbleSizeUseCase(initial: BubbleSize = BubbleSize.MEDIUM) : ObserveBubbleSizeUseCase {
    val size = MutableStateFlow(initial)

    override fun invoke() = size
}

/** Records each size in [saved]. */
class FakeSetBubbleSizeUseCase : SetBubbleSizeUseCase {
    val saved = mutableListOf<BubbleSize>()

    override suspend fun invoke(size: BubbleSize) {
        saved += size
    }
}
