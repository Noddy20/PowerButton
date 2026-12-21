package com.core.analytics.di

import android.content.Context
import com.core.analytics.Analytics
import com.core.analytics.FirebaseAnalyticsLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AnalyticsModule {
    @Provides
    @Singleton
    fun providesAnalytics(@ApplicationContext context: Context): Analytics = FirebaseAnalyticsLogger(context)
}
