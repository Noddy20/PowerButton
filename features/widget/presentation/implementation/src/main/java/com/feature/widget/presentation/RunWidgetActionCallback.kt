package com.feature.widget.presentation

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Runs the tapped button's action. Glance creates this class by reflection, so it has no
 * constructor parameters: the action comes as a parameter and the use case from [WidgetEntryPoint].
 */
internal class RunWidgetActionCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val action = parameters[ACTION]?.let(::actionNamed) ?: return
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        if (entryPoint.runAction()(action) == ActionResult.ServiceDisabled) {
            // A widget can't open the app from the background, so it says what to do instead.
            withContext(Dispatchers.Main) {
                Toast.makeText(context, R.string.widget_service_off, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        val ACTION = ActionParameters.Key<String>("action")
    }
}

/** The [Action] stored under [name], or null for a name this version doesn't know. */
internal fun actionNamed(name: String): Action? = Action.entries.firstOrNull { it.name == name }

/** A tap that runs [action]. */
internal fun runActionOnClick(action: Action) =
    actionRunCallback<RunWidgetActionCallback>(actionParametersOf(RunWidgetActionCallback.ACTION to action.name))
