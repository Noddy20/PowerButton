package com.nnk.powerbutton.di

import com.core.edition.AppEdition
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** playFree edition. Each flavour source set has its own EditionModule. */
@Module
@InstallIn(SingletonComponent::class)
internal object EditionModule {

    @Provides
    fun providesAppEdition(): AppEdition = AppEdition(
        editionName = "PowerButton",
        showsAds = true,
        hasShortcuts = false,
        proStoreUri = "market://details?id=com.nnk.powerbutton.pro"
    )
}
