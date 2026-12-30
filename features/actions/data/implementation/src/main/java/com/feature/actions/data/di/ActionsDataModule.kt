package com.feature.actions.data.di

import android.content.Context
import android.media.AudioManager
import com.core.storage.preference.Preference
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.globalaction.GlobalActionControllerImpl
import com.feature.actions.data.haptics.HapticsSettingRepository
import com.feature.actions.data.haptics.HapticsSettingRepositoryImpl
import com.feature.actions.data.screenshot.CountdownNotice
import com.feature.actions.data.screenshot.ScreenshotDelayRepository
import com.feature.actions.data.screenshot.ScreenshotDelayRepositoryImpl
import com.feature.actions.data.screenshot.ToastCountdownNotice
import com.feature.actions.data.service.AccessibilityServiceHolder
import com.feature.actions.data.volume.VolumeController
import com.feature.actions.data.volume.VolumeControllerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ActionsDataModule {

    @Provides
    @Singleton
    fun providesVolumeController(@ApplicationContext context: Context): VolumeController =
        VolumeControllerImpl(requireNotNull(context.getSystemService(AudioManager::class.java)))

    @Provides
    @Singleton
    fun providesHapticsSettingRepository(preference: Preference): HapticsSettingRepository =
        HapticsSettingRepositoryImpl(preference)

    @Provides
    @Singleton
    fun providesScreenshotDelayRepository(preference: Preference): ScreenshotDelayRepository =
        ScreenshotDelayRepositoryImpl(preference)

    @Provides
    @Singleton
    fun providesCountdownNotice(@ApplicationContext context: Context): CountdownNotice = ToastCountdownNotice(context)

    @Provides
    @Singleton
    fun providesGlobalActionController(holder: AccessibilityServiceHolder): GlobalActionController =
        GlobalActionControllerImpl(holder)
}
