package com.nnk.powerbutton.di

import com.core.edition.AppEdition
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** playPaid edition. Each flavour source set has its own EditionModule. */
@Module
@InstallIn(SingletonComponent::class)
internal object EditionModule {

    @Provides
    fun providesAppEdition(): AppEdition = AppEdition(
        editionName = "PowerButton Pro",
        showsAds = false,
        hasShortcuts = true,
        proStoreUri = null
    )
}
