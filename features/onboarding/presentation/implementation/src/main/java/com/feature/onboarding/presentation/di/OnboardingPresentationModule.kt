package com.feature.onboarding.presentation.di

import com.core.analytics.Analytics
import com.core.architecture.presentation.navigation.EntryProviderInstaller
import com.feature.home.presentation.navigation.HomeRoute
import com.feature.onboarding.presentation.disclosure.AccessibilityDisclosureRoute
import com.feature.onboarding.presentation.navigation.AccessibilityDisclosureKey
import com.feature.onboarding.presentation.navigation.OnboardingRoute
import com.feature.onboarding.presentation.welcome.WelcomeRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object OnboardingPresentationModule {
    /** Welcome, then the disclosure, which replaces onboarding with home when it finishes. */
    @Provides
    @IntoSet
    fun providesOnboardingEntries(analytics: Analytics): EntryProviderInstaller = EntryProviderInstaller { navigator ->
        entry<OnboardingRoute> {
            WelcomeRoute(
                analytics = analytics,
                onGetStartedClick = { navigator.navigate(AccessibilityDisclosureKey) }
            )
        }
        entry<AccessibilityDisclosureKey> {
            AccessibilityDisclosureRoute(onFinish = { navigator.replaceAll(HomeRoute) })
        }
    }
}
