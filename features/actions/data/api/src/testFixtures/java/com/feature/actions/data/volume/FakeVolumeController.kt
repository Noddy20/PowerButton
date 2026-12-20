package com.feature.actions.data.volume

/** Records every [adjust] call in [calls] and answers with [accepts]. */
class FakeVolumeController : VolumeController {
    val calls = mutableListOf<VolumeDirection>()
    var accepts = true

    override fun adjust(direction: VolumeDirection): Boolean {
        calls += direction
        return accepts
    }
}
