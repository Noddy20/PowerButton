package com.feature.actions.domain.di

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.haptics.HapticsSettingRepository
import com.feature.actions.data.screenshot.CountdownNotice
import com.feature.actions.data.screenshot.ScreenshotDelayRepository
import com.feature.actions.data.volume.VolumeController
import com.feature.actions.domain.haptics.HapticFeedback
import com.feature.actions.domain.haptics.HapticFeedbackImpl
import com.feature.actions.domain.usecase.DismissNotificationShadeUseCase
import com.feature.actions.domain.usecase.DismissNotificationShadeUseCaseImpl
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCase
import com.feature.actions.domain.usecase.ObserveServiceEnabledUseCaseImpl
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.actions.domain.usecase.RunActionUseCaseImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
internal object ActionsDomainModule {

    @Provides
    @Singleton
    fun providesHapticFeedback(
        repository: HapticsSettingRepository,
        dispatchersProvider: DispatchersProvider
    ): HapticFeedback = HapticFeedbackImpl(repository, CoroutineScope(SupervisorJob() + dispatchersProvider.default))

    @Provides
    @Singleton
    fun providesRunActionUseCase(
        volumeController: VolumeController,
        globalActionController: GlobalActionController,
        screenshotDelay: ScreenshotDelayRepository,
        countdownNotice: CountdownNotice,
        dispatchersProvider: DispatchersProvider
    ): RunActionUseCase = RunActionUseCaseImpl(
        volumeController = volumeController,
        globalActionController = globalActionController,
        screenshotDelay = screenshotDelay,
        countdownNotice = countdownNotice,
        // The process lives as long as the Accessibility service is connected, which a screenshot needs.
        countdownScope = CoroutineScope(SupervisorJob() + dispatchersProvider.main),
        dispatchersProvider = dispatchersProvider
    )

    @Provides
    @Singleton
    fun providesObserveServiceEnabledUseCase(
        globalActionController: GlobalActionController
    ): ObserveServiceEnabledUseCase = ObserveServiceEnabledUseCaseImpl(globalActionController)

    @Provides
    fun providesDismissNotificationShadeUseCase(
        globalActionController: GlobalActionController,
        dispatchersProvider: DispatchersProvider
    ): DismissNotificationShadeUseCase =
        DismissNotificationShadeUseCaseImpl(globalActionController, dispatchersProvider)
}
