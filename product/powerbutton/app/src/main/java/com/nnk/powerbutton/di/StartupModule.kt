package com.nnk.powerbutton.di

import com.core.startup.AppStartListener
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
internal interface StartupModule {
    /** Declared so the set exists, empty, in builds where no feature adds to it. */
    @Multibinds
    fun appStartListeners(): Set<AppStartListener>
}
