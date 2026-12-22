package com.feature.widget.presentation.di

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.startup.AppStartListener
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import com.feature.widget.presentation.PowerButtonWidget
import com.feature.widget.presentation.WidgetRefresher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object WidgetModule {

    @Provides
    @IntoSet
    fun providesWidgetRefresher(
        @ApplicationContext context: Context,
        observeShownActions: ObserveShownActionsUseCase,
        dispatchers: DispatchersProvider
    ): AppStartListener = WidgetRefresher(observeShownActions, dispatchers) { PowerButtonWidget().updateAll(context) }
}
