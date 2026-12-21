package com.nnk.powerbutton.di

import com.core.crashreporting.CrashReporter
import com.core.crashreporting.LoggedError
import com.core.logger.Logger
import com.core.startup.AppStartListener
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
internal interface StartupModule {
    /** Declared so the set exists, empty, in builds where no feature adds to it. */
    @Multibinds
    fun appStartListeners(): Set<AppStartListener>

    companion object {
        /** Errors logged anywhere in the app go to the crash reporter as non-fatal reports. */
        @Provides
        @IntoSet
        fun providesLoggerForwarding(crashReporter: CrashReporter): AppStartListener = AppStartListener {
            Logger.errorListener = Logger.ErrorListener { message, t ->
                crashReporter.recordNonFatal(t ?: LoggedError(message.orEmpty()), message)
            }
        }
    }
}
