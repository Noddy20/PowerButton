package com.feature.home.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.core.ads.AdsController
import com.core.architecture.presentation.navigation.EntryProviderInstaller
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.home.presentation.navigation.BackStackNavigator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The app's only activity. It hosts a Navigation 3 back stack and gets every screen from the
 * features' [EntryProviderInstaller]s, so it depends on no other feature's implementation.
 */
@AndroidEntryPoint
internal class HomeActivity : ComponentActivity() {
    @Inject
    lateinit var entryProviderInstallers: Set<@JvmSuppressWildcards EntryProviderInstaller>

    @Inject
    lateinit var adsController: AdsController

    private val startDestinationViewModel: StartDestinationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Asks for ad consent where the law needs it; nothing happens in the builds without ads.
        adsController.gatherConsent(this)
        setContent { AppContent() }
    }

    @Composable
    private fun AppContent() {
        PowerButtonTheme {
            val startDestination by startDestinationViewModel.startDestination.collectAsStateWithLifecycle()
            // Blank for the moment it takes to read the onboarding flag. After a configuration
            // change or process death the saved back stack wins over startDestination.
            startDestination?.let { AppNavDisplay(it) }
        }
    }

    @Composable
    private fun AppNavDisplay(startDestination: NavKey) {
        val backStack = rememberNavBackStack(startDestination)
        val navigator = remember(backStack) { BackStackNavigator(backStack) }
        NavDisplay(
            backStack = backStack,
            onBack = navigator::back,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entryProviderInstallers.forEach { installer -> with(installer) { install(navigator) } }
            }
        )
    }
}
