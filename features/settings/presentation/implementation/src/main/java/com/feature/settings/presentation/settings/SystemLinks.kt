package com.feature.settings.presentation.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri
import com.core.logger.Logger

private const val DONT_KILL_MY_APP = "https://dontkillmyapp.com/"

/** The public repository, which also holds the Apache-2.0 LICENSE. */
internal const val SOURCE_CODE_URL = "https://github.com/Noddy20/PowerButton"

/** The privacy policy, published from the repository's docs folder with GitHub Pages. */
internal const val PRIVACY_POLICY_URL = "https://noddy20.github.io/PowerButton/privacy"

/**
 * dontkillmyapp.com's page for [manufacturer], such as https://dontkillmyapp.com/samsung, or its
 * home page when the manufacturer is unknown.
 */
internal fun dontKillMyAppUrl(manufacturer: String?): String {
    val slug = manufacturer.orEmpty().trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
    return DONT_KILL_MY_APP + slug
}

/** Opens the system list of apps and their battery optimisation, or app info where it's missing. */
internal fun Context.openBatteryOptimizationSettings() {
    try {
        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    } catch (e: ActivityNotFoundException) {
        Logger.w("No battery optimisation settings, opening app info", e)
        openUrlOrLog(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri()))
    }
}

/** Opens [url] in the browser. */
internal fun Context.openUrl(url: String) = openUrlOrLog(Intent(Intent.ACTION_VIEW, url.toUri()))

private fun Context.openUrlOrLog(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Logger.w("No app opens ${intent.data}", e)
    }
}
