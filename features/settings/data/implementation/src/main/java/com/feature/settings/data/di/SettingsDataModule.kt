package com.feature.settings.data.di

import com.core.storage.preference.Preference
import com.feature.settings.data.repository.ActionsShownRepository
import com.feature.settings.data.repository.ActionsShownRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object SettingsDataModule {

    @Provides
    @Singleton
    fun providesActionsShownRepository(preference: Preference): ActionsShownRepository =
        ActionsShownRepositoryImpl(preference)
}
