package com.feature.settings.domain.di

import com.feature.actions.data.haptics.HapticsSettingRepository
import com.feature.settings.data.repository.ActionsShownRepository
import com.feature.settings.domain.usecase.ObserveHapticsEnabledUseCase
import com.feature.settings.domain.usecase.ObserveHapticsEnabledUseCaseImpl
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import com.feature.settings.domain.usecase.ObserveShownActionsUseCaseImpl
import com.feature.settings.domain.usecase.SetHapticsEnabledUseCase
import com.feature.settings.domain.usecase.SetHapticsEnabledUseCaseImpl
import com.feature.settings.domain.usecase.SetShownActionsUseCase
import com.feature.settings.domain.usecase.SetShownActionsUseCaseImpl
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
}
