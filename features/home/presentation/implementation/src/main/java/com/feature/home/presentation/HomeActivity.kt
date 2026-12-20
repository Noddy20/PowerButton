package com.feature.home.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.core.architecture.presentation.navigation.EntryProviderInstaller
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.home.presentation.navigation.BackStackNavigator
import com.feature.home.presentation.navigation.HomeRoute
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PowerButtonTheme {
                val backStack = rememberNavBackStack(HomeRoute)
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
    }
}
