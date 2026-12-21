package com.feature.floatingbutton.data.bubble

import com.core.storage.preference.Preference
import com.core.storage.preference.PreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

internal class BubblePositionRepositoryImpl(private val preference: Preference) : BubblePositionRepository {

    override val position: Flow<BubblePosition?> =
        combine(preference.getValueFlow(X, UNSET), preference.getValueFlow(Y, UNSET)) { x, y ->
            if (x == UNSET || y == UNSET) null else BubblePosition(x, y)
        }

    override suspend fun save(position: BubblePosition) {
        preference.setValue(X, position.x)
        preference.setValue(Y, position.y)
    }

    private companion object {
        val X = PreferencesKey.IntKey("bubble_x")
        val Y = PreferencesKey.IntKey("bubble_y")

        // Positions are clamped on screen, so they are never negative.
        const val UNSET = -1
    }
}
