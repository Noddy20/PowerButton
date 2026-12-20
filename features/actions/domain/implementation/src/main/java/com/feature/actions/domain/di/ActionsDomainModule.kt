package com.feature.actions.domain.di

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.haptics.HapticsSettingRepository
import com.feature.actions.domain.haptics.HapticFeedback
import com.feature.actions.domain.haptics.HapticFeedbackImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
internal object ActionsDomainModule {

    @Provides
    @Singleton
    fun providesHapticFeedback(
        repository: HapticsSettingRepository,
        dispatchersProvider: DispatchersProvider
    ): HapticFeedback = HapticFeedbackImpl(repository, CoroutineScope(SupervisorJob() + dispatchersProvider.default))
}
