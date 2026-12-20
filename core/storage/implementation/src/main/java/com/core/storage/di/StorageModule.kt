package com.core.storage.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.storage.preference.Preference
import com.core.storage.preference.PreferenceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.preferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "preferences")

@Module
@InstallIn(SingletonComponent::class)
internal object StorageModule {

    @Provides
    @Singleton
    fun providesPreference(@ApplicationContext context: Context, dispatchersProvider: DispatchersProvider): Preference =
        PreferenceImpl(context.preferencesDataStore, dispatchersProvider)
}
