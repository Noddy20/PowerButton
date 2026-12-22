package com.nnk.powerbutton.di

import com.feature.floatingbutton.data.bubble.BubbleSize
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * playFree has no floating button, tiles or widget, so their modules aren't in this build. These
 * bindings stand in for the contracts Home and Settings still inject.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object NoShortcutsModule {

    @Provides
    fun providesFloatingButtonSettingsRepository(): FloatingButtonSettingsRepository = NoFloatingButton
}

/** Always off; turning it on does nothing. */
internal object NoFloatingButton : FloatingButtonSettingsRepository {
    override val isEnabled: Flow<Boolean> = flowOf(false)

    override val isBubbleHidden: Flow<Boolean> = flowOf(false)

    override val bubbleSize: Flow<BubbleSize> = flowOf(BubbleSize.MEDIUM)

    override val isStartOnBoot: Flow<Boolean> = flowOf(false)

    override suspend fun setEnabled(enabled: Boolean) = Unit

    override suspend fun setBubbleHidden(hidden: Boolean) = Unit

    override suspend fun setBubbleSize(size: BubbleSize) = Unit

    override suspend fun setStartOnBoot(enabled: Boolean) = Unit
}
