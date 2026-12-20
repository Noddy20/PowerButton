package com.core.edition

/**
 * What the installed build offers. Each flavour of the app binds one, and features
 * read capabilities from it instead of checking `BuildConfig.FLAVOR`.
 */
data class AppEdition(
    /** Shown in the top app bar: a brand name, so it isn't translated. */
    val editionName: String,
    /** Banner and interstitial ads (playFree). */
    val showsAds: Boolean,
    /** Floating button, Quick Settings tiles and widget (playPaid, fdroid). */
    val hasShortcuts: Boolean,
    /** Store link to the Pro app, or null when this build is already Pro. */
    val proStoreUri: String?
)
