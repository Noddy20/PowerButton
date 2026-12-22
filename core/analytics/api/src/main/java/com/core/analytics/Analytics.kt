package com.core.analytics

/**
 * Usage analytics. The Play builds send events to Firebase when the user's consent allows it; the
 * F-Droid build binds one that sends nothing.
 */
interface Analytics {
    fun log(event: AnalyticsEvent)
}
