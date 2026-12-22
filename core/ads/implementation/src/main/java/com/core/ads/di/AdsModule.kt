package com.core.ads.di

import android.app.Application
import android.content.Context
import android.os.SystemClock
import com.core.ads.AdMobAdsController
import com.core.ads.AdMobInterstitial
import com.core.ads.AdsController
import com.core.ads.CountingInterstitialGate
import com.core.ads.InterstitialGate
import com.core.analytics.AnalyticsConsent
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.storage.preference.Preference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.withContext

@Module
@InstallIn(SingletonComponent::class)
internal object AdsModule {
    @Provides
    @Singleton
    fun providesAdsController(
        @ApplicationContext context: Context,
        interstitial: AdMobInterstitial,
        analyticsConsent: AnalyticsConsent,
        dispatchers: DispatchersProvider
    ): AdsController = AdMobAdsController(context, interstitial, analyticsConsent, dispatchers)

    @Provides
    @Singleton
    fun providesInterstitial(@ApplicationContext context: Context): AdMobInterstitial =
        AdMobInterstitial(context.applicationContext as Application)

    @Provides
    @Singleton
    fun providesInterstitialGate(
        preference: Preference,
        interstitial: AdMobInterstitial,
        dispatchers: DispatchersProvider
    ): InterstitialGate = CountingInterstitialGate(
        preference = preference,
        isAdReady = { interstitial.isReady },
        showAd = { withContext(dispatchers.main) { interstitial.show() } },
        now = SystemClock::elapsedRealtime
    )
}
