package com.feature.home.presentation.di

import com.core.architecture.presentation.navigation.EntryProviderInstaller
import com.feature.home.presentation.home.HomeRoute as HomeScreenRoute
import com.feature.home.presentation.navigation.HomeRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object HomePresentationModule {
    @Provides
    @IntoSet
    fun providesHomeEntries(): EntryProviderInstaller = EntryProviderInstaller {
        entry<HomeRoute> { HomeScreenRoute() }
    }
}
