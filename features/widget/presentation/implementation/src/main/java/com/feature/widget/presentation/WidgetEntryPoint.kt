package com.feature.widget.presentation

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.domain.usecase.RunActionUseCase
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Glance creates the widget and its action callbacks itself, so they get their dependencies here. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface WidgetEntryPoint {
    fun runAction(): RunActionUseCase

    fun observeShownActions(): ObserveShownActionsUseCase

    fun dispatchers(): DispatchersProvider
}
