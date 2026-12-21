package com.core.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.core.logger.Logger
import com.core.multithreading.coroutines.DispatchersProvider
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** AdMob behind Google's consent platform (UMP). Nothing loads until consent allows ads. */
internal class AdMobAdsController(
    private val context: Context,
    private val interstitial: AdMobInterstitial,
    private val dispatchers: DispatchersProvider
) : AdsController {
    private val consentInformation: ConsentInformation = UserMessagingPlatform.getConsentInformation(context)
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val isSdkStarted = AtomicBoolean(false)
    private val privacyOptionsRequired = MutableStateFlow(false)

    /** True once the ads SDK has started, which it does only after consent allows ads. */
    private val canLoadAds = MutableStateFlow(false)

    override val isPrivacyOptionsRequired: StateFlow<Boolean> = privacyOptionsRequired.asStateFlow()

    override fun gatherConsent(activity: Activity) {
        consentInformation.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            { UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, ::onConsentFormDone) },
            ::onConsentFormDone
        )
        // Consent stored in an earlier session lets ads start without waiting for the update.
        onConsentKnown()
    }

    override fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, ::onConsentFormDone)
    }

    @Composable
    override fun Banner(modifier: Modifier) {
        val canLoad by canLoadAds.collectAsStateWithLifecycle()
        if (canLoad) AdMobBanner(modifier)
    }

    private fun onConsentFormDone(error: FormError?) {
        if (error != null) Logger.w("Consent form: ${error.errorCode} ${error.message}")
        onConsentKnown()
    }

    private fun onConsentKnown() {
        privacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus == PrivacyOptionsRequirementStatus.REQUIRED
        if (consentInformation.canRequestAds() && isSdkStarted.compareAndSet(false, true)) {
            // Google asks for the SDK to start off the main thread.
            scope.launch {
                MobileAds.initialize(context) {
                    canLoadAds.value = true
                    scope.launch(dispatchers.main) { interstitial.preload() }
                }
            }
        }
    }
}
