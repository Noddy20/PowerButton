package com.feature.home.presentation.home

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.feature.widget.presentation.HomeScreenWidget

/**
 * Asks the launcher to pin the widget; the launcher shows its own confirmation. Returns false when
 * the launcher can't pin widgets, so the user adds it by hand.
 */
internal fun Context.requestPinWidget(): Boolean {
    val manager = AppWidgetManager.getInstance(this)
    if (!manager.isRequestPinAppWidgetSupported) return false
    return manager.requestPinAppWidget(ComponentName(packageName, HomeScreenWidget.RECEIVER), null, null)
}
