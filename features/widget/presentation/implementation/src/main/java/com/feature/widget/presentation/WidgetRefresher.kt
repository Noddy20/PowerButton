package com.feature.widget.presentation

import com.core.multithreading.coroutines.DispatchersProvider
import com.core.startup.AppStartListener
import com.feature.settings.domain.usecase.ObserveShownActionsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Redraws the widgets when the actions picked in Settings change. A widget's own session ends
 * shortly after each update, so a change made later wouldn't reach it otherwise. It also redraws
 * once when the app starts: the widgets may show picks from before the process last ended, and
 * with no widget placed the update does nothing.
 */
internal class WidgetRefresher(
    private val observeShownActions: ObserveShownActionsUseCase,
    dispatchers: DispatchersProvider,
    private val refresh: suspend () -> Unit
) : AppStartListener {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.default)

    override fun onAppStart() {
        scope.launch {
            observeShownActions().distinctUntilChanged().collect { refresh() }
        }
    }
}
