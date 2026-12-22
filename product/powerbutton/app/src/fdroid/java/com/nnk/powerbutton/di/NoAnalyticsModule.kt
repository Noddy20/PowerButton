package com.nnk.powerbutton.di

import com.core.analytics.Analytics
import com.core.analytics.AnalyticsConsent
import com.core.analytics.AnalyticsEvent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The F-Droid build collects nothing. */
@Module
@InstallIn(SingletonComponent::class)
internal object NoAnalyticsModule {
    @Provides
    fun providesAnalytics(): Analytics = NoAnalytics

    @Provides
    fun providesAnalyticsConsent(): AnalyticsConsent = NoAnalyticsConsent
}

/** Drops every event. */
internal object NoAnalytics : Analytics {
    override fun log(event: AnalyticsEvent) = Unit
}

/** Nothing is collected, so there's nothing to ask. */
internal object NoAnalyticsConsent : AnalyticsConsent {
    override val isGranted: Flow<Boolean> = flowOf(false)
    override val isOptInPending: Flow<Boolean> = flowOf(false)
    override val hasToggle: Boolean = false

    override suspend fun setGranted(granted: Boolean) = Unit

    override fun onAdConsent(allowsAnalytics: Boolean) = Unit
}
