package com.feature.widget.presentation

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.feature.actions.domain.model.Action
import com.feature.actions.presentation.iconRes
import com.feature.actions.presentation.labelRes
import com.feature.widget.presentation.layout.ActionsRowLayout
import com.feature.widget.presentation.layout.WidgetButton
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

/** The home-screen widget: a row of the actions picked in Settings. */
internal class PowerButtonWidget : GlanceAppWidget() {
    // Exact gives full control at each size without holding a layout per size in the host's memory.
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val shownActions = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
            .observeShownActions()()
        val initial = shownActions.first()
        provideContent {
            // Follows Settings while the widget's session is open; WidgetRefresher updates it after.
            val actions by shownActions.collectAsState(initial)
            GlanceTheme { ActionsRowLayout(actions.map { it.toButton(context) }) }
        }
    }

    private fun Action.toButton(context: Context) =
        WidgetButton(iconRes = iconRes, label = context.getString(labelRes), onClick = runActionOnClick(this))
}

/** The receiver the manifest registers for [PowerButtonWidget]. */
internal class PowerButtonWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PowerButtonWidget()
}
