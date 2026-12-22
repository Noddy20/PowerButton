package com.feature.floatingbutton.data.boot

/** The device boot count (`Settings.Global.BOOT_COUNT`) last seen by the floating button. */
interface BootCountRepository {
    /** Null until a count is first saved. */
    suspend fun lastBootCount(): Int?

    suspend fun setLastBootCount(count: Int)
}
