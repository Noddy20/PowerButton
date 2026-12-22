package com.feature.floatingbutton.presentation.overlay

import android.content.Context
import android.provider.Settings

/** Reads how many times the device has booted, or null when it isn't known. */
internal fun interface BootCount {
    fun read(context: Context): Int?
}

/** `Settings.Global.BOOT_COUNT`, which goes up by one on every boot. */
internal object SystemBootCount : BootCount {
    override fun read(context: Context): Int? =
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1).takeIf { it >= 0 }
}
