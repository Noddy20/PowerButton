package com.feature.actions.data.screenshot

/** Records [show] and [dismiss] calls in [calls], in order: "show 3", "dismiss". */
class FakeCountdownNotice : CountdownNotice {
    val calls = mutableListOf<String>()

    override fun show(seconds: Int) {
        calls += "show $seconds"
    }

    override fun dismiss() {
        calls += "dismiss"
    }
}
