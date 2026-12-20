package com.feature.actions.data.volume

/**
 * Changes the volume of the stream the system picks (media while something plays, ring
 * otherwise) and shows the system volume panel. Needs no Accessibility service.
 */
interface VolumeController {
    /** @return false when the system refused, for example muting the ringer in Do Not Disturb. */
    fun adjust(direction: VolumeDirection): Boolean
}
