package com.feature.floatingbutton.data.repository

import com.feature.floatingbutton.data.bubble.BubbleSize
import kotlinx.coroutines.flow.MutableStateFlow

/** An in-memory [FloatingButtonSettingsRepository], off at first like the real one. */
class FakeFloatingButtonSettingsRepository : FloatingButtonSettingsRepository {
    override val isEnabled = MutableStateFlow(false)
    override val isBubbleHidden = MutableStateFlow(false)
    override val bubbleSize = MutableStateFlow(BubbleSize.MEDIUM)
    override val isStartOnBoot = MutableStateFlow(true)

    override suspend fun setEnabled(enabled: Boolean) {
        isEnabled.value = enabled
    }

    override suspend fun setBubbleHidden(hidden: Boolean) {
        isBubbleHidden.value = hidden
    }

    override suspend fun setBubbleSize(size: BubbleSize) {
        bubbleSize.value = size
    }

    override suspend fun setStartOnBoot(enabled: Boolean) {
        isStartOnBoot.value = enabled
    }
}
