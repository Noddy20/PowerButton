package com.feature.onboarding.data.di

import android.content.Context
import android.os.Build
import com.core.storage.preference.Preference
import com.feature.onboarding.data.repository.OnboardingRepository
import com.feature.onboarding.data.repository.OnboardingRepositoryImpl
import com.feature.onboarding.data.restricted.RestrictedSettingsRepository
import com.feature.onboarding.data.restricted.RestrictedSettingsRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object OnboardingDataModule {

    @Provides
    @Singleton
    fun providesOnboardingRepository(preference: Preference): OnboardingRepository =
        OnboardingRepositoryImpl(preference)

    @Provides
    fun providesRestrictedSettingsRepository(@ApplicationContext context: Context): RestrictedSettingsRepository =
        RestrictedSettingsRepositoryImpl(Build.VERSION.SDK_INT) {
            // minSdk is 28; getInstallSourceInfo needs 30.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName)
            }
        }
}
