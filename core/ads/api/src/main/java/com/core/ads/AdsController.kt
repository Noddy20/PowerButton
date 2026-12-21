package com.core.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Ads in the free Play build. The other builds bind one that shows nothing, so screens call it
 * the same way in every build and never check the edition themselves.
 */
interface AdsController {
    /** The banner slot under the top app bar. Empty, taking no space, when there's no ad. */
    @Composable
    fun Banner(modifier: Modifier)
}
