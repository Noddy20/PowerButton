package com.feature.actions.data.globalaction

import kotlinx.coroutines.flow.MutableStateFlow

/** Records every [perform] call in [calls] and answers with [outcome]. The service starts connected. */
class FakeGlobalActionController : GlobalActionController {
    val calls = mutableListOf<GlobalAction>()
    var outcome = GlobalActionOutcome.DONE
    override val isServiceConnected = MutableStateFlow(true)

    override fun perform(action: GlobalAction): GlobalActionOutcome {
        calls += action
        return outcome
    }
}
