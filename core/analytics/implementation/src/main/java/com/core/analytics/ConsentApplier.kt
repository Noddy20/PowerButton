package com.core.analytics

import com.core.multithreading.coroutines.DispatchersProvider
import com.core.startup.AppStartListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Passes every change of [consent] to [apply] for the life of the process. */
internal class ConsentApplier(
    private val consent: AnalyticsConsent,
    dispatchers: DispatchersProvider,
    private val apply: (granted: Boolean) -> Unit
) : AppStartListener {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.default)

    override fun onAppStart() {
        scope.launch { consent.isGranted.distinctUntilChanged().collect(apply) }
    }
}
