package com.feature.home.presentation.di

import com.core.ads.AdsController
import com.core.architecture.presentation.navigation.EntryProviderInstaller
import com.feature.home.presentation.home.HomeRoute as HomeScreenRoute
import com.feature.home.presentation.navigation.HomeRoute
import com.feature.onboarding.presentation.navigation.AccessibilityDisclosureKey
import com.feature.settings.presentation.navigation.SettingsKey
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
    fun providesHomeEntries(adsController: AdsController): EntryProviderInstaller =
        EntryProviderInstaller { navigator ->
            entry<HomeRoute> {
                HomeScreenRoute(
                    onOpenAccessibilityDisclosure = { navigator.navigate(AccessibilityDisclosureKey) },
                    onOpenSettings = { navigator.navigate(SettingsKey) },
                    adsController = adsController
                )
            }
        }
}
