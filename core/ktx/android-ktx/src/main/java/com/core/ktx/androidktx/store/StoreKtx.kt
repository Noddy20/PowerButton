package com.core.ktx.androidktx.store

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.core.logger.Logger

private const val MARKET_PREFIX = "market://"
private const val PLAY_WEB_PREFIX = "https://play.google.com/store/apps/"

/**
 * The Play web page for a `market://` store link, to open when no store app handles it. Null for
 * any other link, which has no fallback.
 */
fun playWebFallback(storeUri: String): String? =
    if (storeUri.startsWith(MARKET_PREFIX)) PLAY_WEB_PREFIX + storeUri.removePrefix(MARKET_PREFIX) else null

/** Opens [uri] in a store app, or the Play web page when no app handles a market:// link. */
fun Context.openStore(uri: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri.toUri()))
    } catch (e: ActivityNotFoundException) {
        val webUri = playWebFallback(uri)
        if (webUri == null) {
            Logger.w("No app opens $uri", e)
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, webUri.toUri()))
        } catch (webError: ActivityNotFoundException) {
            Logger.w("No app opens $webUri", webError)
        }
    }
}
