package com.feature.settings.domain.usecase

/** Brings back a bubble the user hid with a long-press; called when the app is opened. */
interface ShowHiddenFloatingButtonUseCase {
    suspend operator fun invoke()
}
