package com.feature.actions.data.service

import android.accessibilityservice.AccessibilityService

/**
 * Lets other features run code while the Accessibility service is connected, without the
 * service depending on them. The floating button uses it to add its overlay window with the
 * service's WindowManager.
 *
 * Bind with `@Provides @IntoSet` (or `@Binds @IntoSet`) in a SingletonComponent module. The set
 * is declared with @Multibinds, so it is simply empty in builds without listeners (playFree).
 * Both calls run on the main thread.
 */
interface ServiceSessionListener {
    fun onConnected(service: AccessibilityService)

    fun onDisconnected()
}
