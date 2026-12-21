package com.core.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.core.analytics.AnalyticsConsent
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
    private val analyticsConsent: AnalyticsConsent,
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

    /**
     * Where GDPR applies, analytics needs consent to purpose 1 of the consent form (storing or
     * reading information on the device), which the form saves in the IAB TCF preferences.
     * Elsewhere, being allowed to request ads is enough.
     */
    private fun allowsAnalytics(): Boolean {
        if (!consentInformation.canRequestAds()) return false
        val tcf = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
        if (tcf.getInt("IABTCF_gdprApplies", 0) != 1) return true
        return tcf.getString("IABTCF_PurposeConsents", "").orEmpty().startsWith("1")
    }

    private fun onConsentKnown() {
        privacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus == PrivacyOptionsRequirementStatus.REQUIRED
        analyticsConsent.onAdConsent(allowsAnalytics())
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
