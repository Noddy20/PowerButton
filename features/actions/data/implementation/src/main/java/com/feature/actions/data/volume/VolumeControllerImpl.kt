package com.feature.actions.data.volume

import android.media.AudioManager
import com.core.logger.Logger

internal class VolumeControllerImpl(private val audioManager: AudioManager) : VolumeController {

    override fun adjust(direction: VolumeDirection): Boolean = try {
        audioManager.adjustSuggestedStreamVolume(
            direction.toAudioManagerDirection(),
            AudioManager.USE_DEFAULT_STREAM_TYPE,
            AudioManager.FLAG_SHOW_UI
        )
        true
    } catch (e: SecurityException) {
        // Changing the ringer in Do Not Disturb needs notification policy access.
        Logger.w("Volume change refused: ${e.message}")
        false
    }

    private fun VolumeDirection.toAudioManagerDirection(): Int = when (this) {
        VolumeDirection.RAISE -> AudioManager.ADJUST_RAISE
        VolumeDirection.LOWER -> AudioManager.ADJUST_LOWER
        VolumeDirection.TOGGLE_MUTE -> AudioManager.ADJUST_TOGGLE_MUTE
        VolumeDirection.SHOW_PANEL -> AudioManager.ADJUST_SAME
    }
}
