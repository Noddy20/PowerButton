package com.feature.actions.domain.usecase

/** Counts its calls in [calls]. */
class FakeDismissNotificationShadeUseCase : DismissNotificationShadeUseCase {
    var calls = 0
        private set

    override suspend fun invoke() {
        calls++
    }
}
