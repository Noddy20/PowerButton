package com.nnk.powerbutton

import android.app.Application
import com.core.startup.AppStartListener
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PowerButtonApplication : Application() {

    @Inject
    lateinit var startListeners: Set<@JvmSuppressWildcards AppStartListener>

    override fun onCreate() {
        // Hilt injects the fields in super.onCreate().
        super.onCreate()
        startListeners.forEach { it.onAppStart() }
    }
}
