package com.feature.actions.domain.usecase

import com.core.multithreading.coroutines.DispatchersProvider
import com.feature.actions.data.globalaction.GlobalAction
import com.feature.actions.data.globalaction.GlobalActionController
import com.feature.actions.data.globalaction.GlobalActionOutcome
import kotlinx.coroutines.withContext

internal class DismissNotificationShadeUseCaseImpl(
    private val globalActionController: GlobalActionController,
    private val dispatchersProvider: DispatchersProvider
) : DismissNotificationShadeUseCase {

    override suspend fun invoke(): Boolean = withContext(dispatchersProvider.main) {
        globalActionController.perform(GlobalAction.DISMISS_NOTIFICATION_SHADE) == GlobalActionOutcome.DONE
    }
}
