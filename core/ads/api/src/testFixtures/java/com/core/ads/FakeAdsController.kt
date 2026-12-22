package com.core.ads

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.MutableStateFlow

/** Records the calls; set [isPrivacyOptionsRequired] to change what the user's region needs. */
class FakeAdsController : AdsController {
    override val isPrivacyOptionsRequired = MutableStateFlow(false)
    var consentRequests = 0
        private set
    var privacyOptionsShown = 0
        private set

    override fun gatherConsent(activity: Activity) {
        consentRequests++
    }

    override fun showPrivacyOptions(activity: Activity) {
        privacyOptionsShown++
    }

    @Composable
    override fun Banner(modifier: Modifier) = Unit
}
