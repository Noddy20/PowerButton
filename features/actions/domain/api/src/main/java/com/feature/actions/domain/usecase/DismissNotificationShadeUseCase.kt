package com.feature.actions.domain.usecase

/**
 * Closes the notification shade and Quick Settings, so an action from a tile happens on the
 * screen below. Does nothing while the Accessibility service is off.
 *
 * Call it only while the shade is open: before API 31 it presses Back, which would otherwise go to
 * the app on screen.
 *
 * @return true when the shade was closed, false when the service is off or the system refused.
 */
interface DismissNotificationShadeUseCase {
    suspend operator fun invoke(): Boolean
}
