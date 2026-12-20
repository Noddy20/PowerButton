package com.feature.actions.domain.usecase

import com.feature.actions.data.globalaction.GlobalActionController
import kotlinx.coroutines.flow.Flow

/**
 * The system binds the service as soon as the user turns it on, and unbinds it when they turn
 * it off, so the connection state is the enabled state and updates without polling on resume.
 */
internal class ObserveServiceEnabledUseCaseImpl(private val globalActionController: GlobalActionController) :
    ObserveServiceEnabledUseCase {
    override fun invoke(): Flow<Boolean> = globalActionController.isServiceConnected
}
