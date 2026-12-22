package com.feature.floatingbutton.presentation.di

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.service.ServiceSessionListener
import com.feature.actions.domain.haptics.HapticFeedback
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.floatingbutton.data.boot.BootCountRepository
import com.feature.floatingbutton.data.bubble.BubbleHintRepository
import com.feature.floatingbutton.data.bubble.BubblePositionRepository
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import com.feature.floatingbutton.presentation.overlay.ComposeOverlayWindow
import com.feature.floatingbutton.presentation.overlay.FloatingButtonOverlay
import com.feature.floatingbutton.presentation.overlay.SystemBootCount
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object FloatingButtonPresentationModule {

    @Provides
    @Singleton
    @IntoSet
    fun providesFloatingButtonOverlay(
        settings: FloatingButtonSettingsRepository,
        positions: BubblePositionRepository,
        hints: BubbleHintRepository,
        runAction: RunActionUseCase,
        hapticFeedback: HapticFeedback,
        observeShownActions: ObserveShownActionsUseCase,
        bootCounts: BootCountRepository,
        dispatchers: DispatchersProvider
    ): ServiceSessionListener = FloatingButtonOverlay(
        settings = settings,
        positions = positions,
        hints = hints,
        runAction = runAction,
        hapticFeedback = hapticFeedback,
        observeShownActions = observeShownActions,
        bootCounts = bootCounts,
        bootCount = SystemBootCount,
        windowFactory = ::ComposeOverlayWindow,
        dispatchers = dispatchers
    )
}
