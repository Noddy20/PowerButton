package com.nnk.powerbutton.di

import com.core.analytics.Analytics
import com.core.analytics.AnalyticsEvent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The F-Droid build collects nothing. */
@Module
@InstallIn(SingletonComponent::class)
internal object NoAnalyticsModule {
    @Provides
    fun providesAnalytics(): Analytics = NoAnalytics
}

/** Drops every event. */
internal object NoAnalytics : Analytics {
    override fun log(event: AnalyticsEvent) = Unit
}
