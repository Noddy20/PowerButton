package com.feature.actions.data.screenshot

import android.content.Context
import android.widget.Toast
import com.feature.actions.data.R

/**
 * The countdown as one toast. A toast can't be updated once shown, and a new one every second
 * would queue up and be rate-limited while the app is in the background, so it says the total.
 * Text toasts still show from the background, where the user usually is by then. It's the long
 * kind, about 3.5 seconds, so it covers most of a short delay and the start of a long one.
 */
internal class ToastCountdownNotice(private val context: Context) : CountdownNotice {
    private var toast: Toast? = null

    override fun show(seconds: Int) {
        dismiss()
        val text = context.resources.getQuantityString(R.plurals.screenshot_countdown, seconds, seconds)
        toast = Toast.makeText(context, text, Toast.LENGTH_LONG).also(Toast::show)
    }

    override fun dismiss() {
        toast?.cancel()
        toast = null
    }
}
