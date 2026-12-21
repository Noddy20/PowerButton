package com.feature.home.presentation.home

private const val MARKET_PREFIX = "market://"
private const val PLAY_WEB_PREFIX = "https://play.google.com/store/apps/"

/**
 * The Play web page for a `market://` store link, to open when no store app handles it. Null for
 * any other link, which has no fallback.
 */
internal fun playWebFallback(storeUri: String): String? =
    if (storeUri.startsWith(MARKET_PREFIX)) PLAY_WEB_PREFIX + storeUri.removePrefix(MARKET_PREFIX) else null
