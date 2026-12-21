package com.feature.widget.presentation

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import com.feature.actions.domain.model.Action as PowerAction
import com.feature.actions.presentation.iconRes
import com.feature.actions.presentation.labelRes
import com.feature.widget.presentation.layout.ActionsRowLayout
import com.feature.widget.presentation.layout.WidgetButton

/** The home-screen widget: a row of action buttons. */
internal class PowerButtonWidget : GlanceAppWidget() {
    // Exact gives full control at each size without holding a layout per size in the host's memory.
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val buttons = PowerAction.entries.map { action ->
            WidgetButton(
                iconRes = action.iconRes,
                label = context.getString(action.labelRes),
                onClick = openApp(context)
            )
        }
        provideContent {
            GlanceTheme { ActionsRowLayout(buttons) }
        }
    }

    // Until taps run the actions themselves, a tap opens PowerButton.
    private fun openApp(context: Context): Action {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent()
        return actionStartActivity(intent)
    }
}

/** The receiver the manifest registers for [PowerButtonWidget]. */
internal class PowerButtonWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PowerButtonWidget()
}
