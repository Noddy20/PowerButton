package com.core.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.core.logger.Logger
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.lang.ref.WeakReference
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * One preloaded AdMob interstitial. It loads again after each show, and it's ready only while one
 * of the app's activities is in front to show it over. Use it on the main thread.
 */
internal class AdMobInterstitial(private val application: Application) {
    private var ad: InterstitialAd? = null
    private var isLoading = false
    private var resumedActivity: WeakReference<Activity>? = null
    private val adUnitId: String = application.getString(R.string.admob_interstitial_id)

    init {
        application.registerActivityLifecycleCallbacks(ResumedActivityTracker())
    }

    val isReady: Boolean get() = ad != null && resumedActivity?.get() != null

    /** Loads an ad unless one is loaded or loading. Call only once ads may be requested. */
    fun preload() {
        if (ad != null || isLoading || adUnitId.isEmpty()) return
        isLoading = true
        InterstitialAd.load(
            application,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    isLoading = false
                    ad = loaded
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    Logger.w("Interstitial didn't load: ${error.code} ${error.message}")
                }
            }
        )
    }

    /** Shows the loaded ad and returns once it's closed: true, or false if it couldn't be shown. */
    suspend fun show(): Boolean {
        val loaded = ad ?: return false
        val activity = resumedActivity?.get() ?: return false
        ad = null
        return suspendCancellableCoroutine { continuation ->
            loaded.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    preload()
                    continuation.resume(true)
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Logger.w("Interstitial didn't show: ${error.code} ${error.message}")
                    preload()
                    continuation.resume(false)
                }
            }
            loaded.show(activity)
        }
    }

    private inner class ResumedActivityTracker : Application.ActivityLifecycleCallbacks {
        override fun onActivityResumed(activity: Activity) {
            resumedActivity = WeakReference(activity)
        }

        override fun onActivityPaused(activity: Activity) {
            if (resumedActivity?.get() === activity) resumedActivity = null
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

        override fun onActivityStarted(activity: Activity) = Unit

        override fun onActivityStopped(activity: Activity) = Unit

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

        override fun onActivityDestroyed(activity: Activity) = Unit
    }
}
