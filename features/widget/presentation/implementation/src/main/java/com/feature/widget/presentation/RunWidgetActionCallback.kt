package com.feature.widget.presentation

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.domain.model.Action
import com.feature.actions.domain.model.ActionResult
import com.feature.actions.domain.usecase.RunActionUseCase
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.withContext

/**
 * Runs the tapped button's action. Glance creates this class by reflection, so it has no
 * constructor parameters: the action comes as a parameter and the use case from [WidgetEntryPoint].
 */
internal class RunWidgetActionCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        WidgetActionRunner(entryPoint.runAction(), entryPoint.dispatchers()) {
            Toast.makeText(context, R.string.widget_service_off, Toast.LENGTH_LONG).show()
        }.run(parameters[ACTION])
    }

    companion object {
        val ACTION = ActionParameters.Key<String>("action")
    }
}

/**
 * Runs the action stored under a button's name. With the Accessibility service off it calls
 * [showServiceOff] on the main thread: a widget can't open the app from the background, so it says
 * what to do instead.
 */
internal class WidgetActionRunner(
    private val runAction: RunActionUseCase,
    private val dispatchers: DispatchersProvider,
    private val showServiceOff: () -> Unit
) {
    suspend fun run(name: String?) {
        val action = name?.let(::actionNamed) ?: return
        if (runAction(action) == ActionResult.ServiceDisabled) withContext(dispatchers.main) { showServiceOff() }
    }
}

/** The [Action] stored under [name], or null for a name this version doesn't know. */
internal fun actionNamed(name: String): Action? = Action.entries.firstOrNull { it.name == name }

/** A tap that runs [action]. */
internal fun runActionOnClick(action: Action) =
    actionRunCallback<RunWidgetActionCallback>(actionParametersOf(RunWidgetActionCallback.ACTION to action.name))
