package com.feature.floatingbutton.data.di

import com.core.storage.preference.Preference
import com.feature.floatingbutton.data.bubble.BubblePositionRepository
import com.feature.floatingbutton.data.bubble.BubblePositionRepositoryImpl
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepository
import com.feature.floatingbutton.data.repository.FloatingButtonSettingsRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object FloatingButtonDataModule {

    @Provides
    @Singleton
    fun providesFloatingButtonSettingsRepository(preference: Preference): FloatingButtonSettingsRepository =
        FloatingButtonSettingsRepositoryImpl(preference)

    @Provides
    @Singleton
    fun providesBubblePositionRepository(preference: Preference): BubblePositionRepository =
        BubblePositionRepositoryImpl(preference)
}
