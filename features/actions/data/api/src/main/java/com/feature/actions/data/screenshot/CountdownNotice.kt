package com.feature.actions.data.screenshot

/** Tells the user a delayed screenshot is coming. Both calls run on the main thread. */
interface CountdownNotice {
    /** Says the screenshot is taken in [seconds]. */
    fun show(seconds: Int)

    /** Takes the notice off the screen, so it isn't in the screenshot. */
    fun dismiss()
}
