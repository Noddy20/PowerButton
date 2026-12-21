package com.feature.settings.presentation.di

import com.core.architecture.presentation.navigation.EntryProviderInstaller
import com.feature.settings.presentation.navigation.SettingsKey
import com.feature.settings.presentation.settings.SettingsRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object SettingsPresentationModule {
    @Provides
    @IntoSet
    fun providesSettingsEntries(): EntryProviderInstaller = EntryProviderInstaller {
        entry<SettingsKey> { SettingsRoute() }
    }
}
