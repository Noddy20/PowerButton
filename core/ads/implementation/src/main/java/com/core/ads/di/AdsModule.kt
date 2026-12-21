package com.core.ads.di

import android.content.Context
import com.core.ads.AdMobAdsController
import com.core.ads.AdsController
import com.core.multithreading.coroutines.DispatchersProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AdsModule {
    @Provides
    @Singleton
    fun providesAdsController(@ApplicationContext context: Context, dispatchers: DispatchersProvider): AdsController =
        AdMobAdsController(context, dispatchers)
}
