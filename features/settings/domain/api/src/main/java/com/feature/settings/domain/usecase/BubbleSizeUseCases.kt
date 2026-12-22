package com.feature.settings.domain.usecase

import com.feature.floatingbutton.data.bubble.BubbleSize
import kotlinx.coroutines.flow.Flow

/** The floating button's size; Medium until the user picks. */
interface ObserveBubbleSizeUseCase {
    operator fun invoke(): Flow<BubbleSize>
}

interface SetBubbleSizeUseCase {
    suspend operator fun invoke(size: BubbleSize)
}
