package com.core.startup

/**
 * Work a feature starts when the app process starts, such as keeping something in sync for the
 * process's lifetime. Bind implementations into a set with `@IntoSet`; the application calls each
 * one once, on the main thread, from `Application.onCreate`. Keep [onAppStart] quick: launch
 * anything longer on a coroutine.
 */
fun interface AppStartListener {
    fun onAppStart()
}
