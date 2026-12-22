package com.core.analytics.di

import android.content.Context
import com.core.analytics.Analytics
import com.core.analytics.AnalyticsConsent
import com.core.analytics.AnalyticsConsentImpl
import com.core.analytics.ConsentApplier
import com.core.analytics.ConsentRegion
import com.core.analytics.FirebaseAnalyticsLogger
import com.core.edition.AppEdition
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.startup.AppStartListener
import com.core.storage.preference.Preference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AnalyticsModule {
    @Provides
    @Singleton
    fun providesFirebaseAnalyticsLogger(@ApplicationContext context: Context) = FirebaseAnalyticsLogger(context)

    @Provides
    fun providesAnalytics(logger: FirebaseAnalyticsLogger): Analytics = logger

    @Provides
    @Singleton
    fun providesAnalyticsConsent(
        @ApplicationContext context: Context,
        preference: Preference,
        edition: AppEdition
    ): AnalyticsConsent = AnalyticsConsentImpl(
        preference = preference,
        followsAdConsent = edition.showsAds,
        needsOptIn = ConsentRegion(context)::needsOptIn
    )

    @Provides
    @IntoSet
    fun providesConsentApplier(
        consent: AnalyticsConsent,
        dispatchers: DispatchersProvider,
        logger: FirebaseAnalyticsLogger
    ): AppStartListener = ConsentApplier(consent, dispatchers, logger::applyConsent)
}
