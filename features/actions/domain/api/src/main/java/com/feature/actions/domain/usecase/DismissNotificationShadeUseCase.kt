package com.feature.actions.domain.usecase

/**
 * Closes the notification shade and Quick Settings, so an action from a tile happens on the
 * screen below. Does nothing while the Accessibility service is off.
 */
interface DismissNotificationShadeUseCase {
    suspend operator fun invoke()
}
