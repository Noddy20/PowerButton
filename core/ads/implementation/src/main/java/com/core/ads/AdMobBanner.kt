package com.core.ads

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * An anchored adaptive banner as wide as the slot. Its height is reserved while the ad loads, so
 * nothing below it moves under the user's finger, and it collapses if no ad comes.
 */
@Composable
internal fun AdMobBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val adUnitId = stringResource(R.string.admob_banner_id)
    if (adUnitId.isEmpty()) return
    var hasFailed by remember { mutableStateOf(false) }
    if (hasFailed) return
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthDp = maxWidth.value.toInt()
        val adSize = remember(widthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
        }
        val adView = remember(adSize) {
            AdView(context).apply {
                this.adUnitId = adUnitId
                setAdSize(adSize)
                adListener = object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        hasFailed = true
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }
        LifecycleResumeEffect(adView) {
            adView.resume()
            onPauseOrDispose { adView.pause() }
        }
        // A new width makes a new AdView: destroy the old one, and attach the new one in its place.
        DisposableEffect(adView) { onDispose { adView.destroy() } }
        key(adView) {
            AndroidView(
                factory = { adView },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(adSize.height.dp)
            )
        }
    }
}
