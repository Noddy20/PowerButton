package com.feature.actions.data.di

import com.feature.actions.data.service.ServiceSessionListener
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/** Declares the listener set, so it's empty rather than missing when no feature adds one. */
@Module
@InstallIn(SingletonComponent::class)
internal interface ServiceSessionListenersModule {
    @Multibinds
    fun serviceSessionListeners(): Set<ServiceSessionListener>
}
