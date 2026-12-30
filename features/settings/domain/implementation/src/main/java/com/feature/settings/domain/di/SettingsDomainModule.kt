package com.feature.settings.domain.di

import com.feature.actions.data.haptics.HapticsSettingRepository
import com.feature.actions.data.screenshot.ScreenshotDelayRepository
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import com.feature.settings.data.repository.ActionsShownRepository
import com.feature.settings.domain.usecase.ObserveBubbleSizeUseCase
import com.feature.settings.domain.usecase.ObserveBubbleSizeUseCaseImpl
import com.feature.settings.domain.usecase.ObserveFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.ObserveFloatingButtonEnabledUseCaseImpl
import com.feature.settings.domain.usecase.ObserveHapticsEnabledUseCase
import com.feature.settings.domain.usecase.ObserveHapticsEnabledUseCaseImpl
import com.feature.settings.domain.usecase.ObserveScreenshotDelayUseCase
import com.feature.settings.domain.usecase.ObserveScreenshotDelayUseCaseImpl
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import com.feature.settings.domain.usecase.ObserveShownActionsUseCaseImpl
import com.feature.settings.domain.usecase.ObserveStartOnBootUseCase
import com.feature.settings.domain.usecase.ObserveStartOnBootUseCaseImpl
import com.feature.settings.domain.usecase.SetBubbleSizeUseCase
import com.feature.settings.domain.usecase.SetBubbleSizeUseCaseImpl
import com.feature.settings.domain.usecase.SetFloatingButtonEnabledUseCase
import com.feature.settings.domain.usecase.SetFloatingButtonEnabledUseCaseImpl
import com.feature.settings.domain.usecase.SetHapticsEnabledUseCase
import com.feature.settings.domain.usecase.SetHapticsEnabledUseCaseImpl
import com.feature.settings.domain.usecase.SetScreenshotDelayUseCase
import com.feature.settings.domain.usecase.SetScreenshotDelayUseCaseImpl
import com.feature.settings.domain.usecase.SetShownActionsUseCase
import com.feature.settings.domain.usecase.SetShownActionsUseCaseImpl
import com.feature.settings.domain.usecase.SetStartOnBootUseCase
import com.feature.settings.domain.usecase.SetStartOnBootUseCaseImpl
import com.feature.settings.domain.usecase.ShowHiddenFloatingButtonUseCase
import com.feature.settings.domain.usecase.ShowHiddenFloatingButtonUseCaseImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object SettingsDomainModule {

    @Provides
    fun providesObserveShownActionsUseCase(repository: ActionsShownRepository): ObserveShownActionsUseCase =
        ObserveShownActionsUseCaseImpl(repository)

    @Provides
    fun providesSetShownActionsUseCase(repository: ActionsShownRepository): SetShownActionsUseCase =
        SetShownActionsUseCaseImpl(repository)

    @Provides
    fun providesObserveHapticsEnabledUseCase(repository: HapticsSettingRepository): ObserveHapticsEnabledUseCase =
        ObserveHapticsEnabledUseCaseImpl(repository)

    @Provides
    fun providesSetHapticsEnabledUseCase(repository: HapticsSettingRepository): SetHapticsEnabledUseCase =
        SetHapticsEnabledUseCaseImpl(repository)

    @Provides
    fun providesObserveScreenshotDelayUseCase(repository: ScreenshotDelayRepository): ObserveScreenshotDelayUseCase =
        ObserveScreenshotDelayUseCaseImpl(repository)

    @Provides
    fun providesSetScreenshotDelayUseCase(repository: ScreenshotDelayRepository): SetScreenshotDelayUseCase =
        SetScreenshotDelayUseCaseImpl(repository)

    @Provides
    fun providesObserveFloatingButtonEnabledUseCase(
        repository: FloatingButtonSettingsRepository
    ): ObserveFloatingButtonEnabledUseCase = ObserveFloatingButtonEnabledUseCaseImpl(repository)

    @Provides
    fun providesSetFloatingButtonEnabledUseCase(
        repository: FloatingButtonSettingsRepository
    ): SetFloatingButtonEnabledUseCase = SetFloatingButtonEnabledUseCaseImpl(repository)

    @Provides
    fun providesShowHiddenFloatingButtonUseCase(
        repository: FloatingButtonSettingsRepository
    ): ShowHiddenFloatingButtonUseCase = ShowHiddenFloatingButtonUseCaseImpl(repository)

    @Provides
    fun providesObserveBubbleSizeUseCase(repository: FloatingButtonSettingsRepository): ObserveBubbleSizeUseCase =
        ObserveBubbleSizeUseCaseImpl(repository)

    @Provides
    fun providesSetBubbleSizeUseCase(repository: FloatingButtonSettingsRepository): SetBubbleSizeUseCase =
        SetBubbleSizeUseCaseImpl(repository)

    @Provides
    fun providesObserveStartOnBootUseCase(repository: FloatingButtonSettingsRepository): ObserveStartOnBootUseCase =
        ObserveStartOnBootUseCaseImpl(repository)

    @Provides
    fun providesSetStartOnBootUseCase(repository: FloatingButtonSettingsRepository): SetStartOnBootUseCase =
        SetStartOnBootUseCaseImpl(repository)
}
