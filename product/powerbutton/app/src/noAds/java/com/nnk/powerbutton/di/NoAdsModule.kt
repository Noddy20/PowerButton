package com.nnk.powerbutton.di

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.core.ads.AdsController
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** playPaid and fdroid have no ads. */
@Module
@InstallIn(SingletonComponent::class)
internal object NoAdsModule {
    @Provides
    fun providesAdsController(): AdsController = NoAdsController
}

/** Shows nothing. */
internal object NoAdsController : AdsController {
    @Composable
    override fun Banner(modifier: Modifier) = Unit
}
