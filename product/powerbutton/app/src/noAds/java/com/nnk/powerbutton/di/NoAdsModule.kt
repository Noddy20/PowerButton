package com.nnk.powerbutton.di

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.core.ads.AdsController
import com.core.ads.InterstitialGate
import com.core.ads.Press
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** playPaid and fdroid have no ads. */
@Module
@InstallIn(SingletonComponent::class)
internal object NoAdsModule {
    @Provides
    fun providesAdsController(): AdsController = NoAdsController

    @Provides
    fun providesInterstitialGate(): InterstitialGate = NoInterstitialGate
}

/** Shows nothing and asks for no consent. */
internal object NoAdsController : AdsController {
    override val isPrivacyOptionsRequired: StateFlow<Boolean> = MutableStateFlow(false)

    override fun gatherConsent(activity: Activity) = Unit

    override fun showPrivacyOptions(activity: Activity) = Unit

    @Composable
    override fun Banner(modifier: Modifier) = Unit
}

/** Runs every action at once. */
internal object NoInterstitialGate : InterstitialGate {
    override suspend fun run(press: Press, action: suspend () -> Unit) = action()
}
