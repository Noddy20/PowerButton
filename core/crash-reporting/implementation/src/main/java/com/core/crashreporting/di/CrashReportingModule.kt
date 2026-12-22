package com.core.crashreporting.di

import android.content.Context
import com.core.analytics.AnalyticsConsent
import com.core.crashreporting.CrashReporter
import com.core.crashreporting.CrashlyticsConsent
import com.core.crashreporting.CrashlyticsReporter
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.startup.AppStartListener
import com.google.firebase.FirebaseApp
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object CrashReportingModule {
    @Provides
    @Singleton
    fun providesCrashlyticsReporter(@ApplicationContext context: Context) =
        CrashlyticsReporter { CrashlyticsReporter.find(FirebaseApp.getApps(context)) }

    @Provides
    fun providesCrashReporter(reporter: CrashlyticsReporter): CrashReporter = reporter

    @Provides
    @IntoSet
    fun providesCrashlyticsConsent(
        consent: AnalyticsConsent,
        dispatchers: DispatchersProvider,
        reporter: CrashlyticsReporter
    ): AppStartListener = CrashlyticsConsent(consent, dispatchers, reporter::setCollectionEnabled)
}
