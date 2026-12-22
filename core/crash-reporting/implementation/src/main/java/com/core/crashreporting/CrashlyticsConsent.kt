package com.core.crashreporting

import com.core.analytics.AnalyticsConsent
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.startup.AppStartListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Turns crash collection on and off with the analytics consent, for the life of the process. */
internal class CrashlyticsConsent(
    private val consent: AnalyticsConsent,
    dispatchers: DispatchersProvider,
    private val setCollectionEnabled: (Boolean) -> Unit
) : AppStartListener {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.default)

    override fun onAppStart() {
        scope.launch { consent.isGranted.distinctUntilChanged().collect(setCollectionEnabled) }
    }
}
