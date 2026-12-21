package com.nnk.powerbutton.di

import com.core.crashreporting.CrashReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Until Crashlytics is added, the Play builds report nothing either. */
@Module
@InstallIn(SingletonComponent::class)
internal object PlayCrashReportingModule {
    @Provides
    fun providesCrashReporter(): CrashReporter = NotYetCrashReporter
}

/** Drops every report. */
internal object NotYetCrashReporter : CrashReporter {
    override fun recordNonFatal(t: Throwable, message: String?) = Unit
}
