package com.feature.actions.domain.haptics

import com.feature.actions.data.haptics.HapticsSettingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

internal class HapticFeedbackImpl(repository: HapticsSettingRepository, scope: CoroutineScope) : HapticFeedback {

    // On until storage says otherwise, which matches the setting's default.
    private val isEnabled = repository.isEnabled.stateIn(scope, SharingStarted.Eagerly, true)

    override fun perform(haptic: () -> Unit) {
        if (isEnabled.value) haptic()
    }
}
