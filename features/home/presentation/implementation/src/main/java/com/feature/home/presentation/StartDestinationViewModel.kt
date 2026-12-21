package com.feature.home.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.feature.home.presentation.navigation.HomeRoute
import com.feature.onboarding.domain.usecase.ObserveOnboardingCompletedUseCase
import com.feature.onboarding.presentation.navigation.OnboardingRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Picks the first screen once: onboarding until it is complete, then home. Later changes to the
 * flag don't move the user; the onboarding screens navigate to home themselves. If the flag can't
 * be read, onboarding is shown, so the user never gets a blank screen.
 */
@HiltViewModel
internal class StartDestinationViewModel @Inject constructor(
    observeOnboardingCompleted: ObserveOnboardingCompletedUseCase
) : ViewModel() {
    private val _startDestination = MutableStateFlow<NavKey?>(null)

    /** Null until the stored flag has been read. */
    val startDestination: StateFlow<NavKey?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val isCompleted = observeOnboardingCompleted()
                .catch { error ->
                    Log.w(TAG, "Couldn't read the onboarding flag, starting with onboarding", error)
                    emit(false)
                }
                .first()
            _startDestination.value = if (isCompleted) HomeRoute else OnboardingRoute
        }
    }
}

private const val TAG = "StartDestination"
