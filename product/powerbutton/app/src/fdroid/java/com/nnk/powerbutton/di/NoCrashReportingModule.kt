package com.nnk.powerbutton.di

import com.core.crashreporting.CrashReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The F-Droid build reports nothing. */
@Module
@InstallIn(SingletonComponent::class)
internal object NoCrashReportingModule {
    @Provides
    fun providesCrashReporter(): CrashReporter = NoCrashReporter
}

/** Drops every report. */
internal object NoCrashReporter : CrashReporter {
    override fun recordNonFatal(t: Throwable, message: String?) = Unit
}
