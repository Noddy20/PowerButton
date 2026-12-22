package com.feature.actions.domain.usecase

/** Counts its calls in [calls] and answers [closes]. */
class FakeDismissNotificationShadeUseCase : DismissNotificationShadeUseCase {
    var calls = 0
        private set
    var closes = true

    override suspend fun invoke(): Boolean {
        calls++
        return closes
    }
}
