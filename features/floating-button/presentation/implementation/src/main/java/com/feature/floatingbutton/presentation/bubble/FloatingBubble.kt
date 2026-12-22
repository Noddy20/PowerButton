package com.feature.floatingbutton.presentation.bubble

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.feature.floatingbutton.presentation.R
import kotlinx.coroutines.delay

/**
 * The collapsed floating button. It fades to 60% after [IDLE_MILLIS] without a touch, and comes
 * back fully when [touchCount] changes.
 */
@Composable
internal fun IdleFadingBubble(touchCount: Int, size: Dp, modifier: Modifier = Modifier) {
    var isIdle by remember { mutableStateOf(false) }
    LaunchedEffect(touchCount) {
        isIdle = false
        delay(IDLE_MILLIS)
        isIdle = true
    }
    val alpha by animateFloatAsState(targetValue = if (isIdle) IDLE_ALPHA else 1f, label = "bubble alpha")
    FloatingBubble(size = size, modifier = modifier.alpha(alpha))
}

/** The collapsed floating button: a primary circle with the power glyph. */
@Composable
internal fun FloatingBubble(modifier: Modifier = Modifier, size: Dp = DEFAULT_BUBBLE_SIZE) {
    // The padding leaves room for the shadow inside the wrap-content window.
    Box(modifier = modifier.padding(Spacing.sm)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 6.dp,
            modifier = Modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(PowerButtonIcons.Power),
                    contentDescription = stringResource(R.string.floating_button_description)
                )
            }
        }
    }
}

private val DEFAULT_BUBBLE_SIZE = 56.dp

internal const val IDLE_MILLIS = 3_000L

private const val IDLE_ALPHA = 0.6f

/** The one-time "Tap to open · Drag to move" chip shown beside the bubble. */
@Composable
internal fun BubbleHintChip(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(BorderRadius.sm),
        color = MaterialTheme.colorScheme.onSurface,
        contentColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.floating_button_hint),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = Spacing.smd, vertical = Spacing.sm)
        )
    }
}

@Preview(name = "Light")
@Composable
private fun FloatingBubbleLightPreview() {
    PowerButtonTheme(darkTheme = false) { FloatingBubble() }
}

@Preview(name = "Dark")
@Composable
private fun FloatingBubbleDarkPreview() {
    PowerButtonTheme(darkTheme = true) { FloatingBubble() }
}

@Preview(name = "Idle")
@Composable
private fun FloatingBubbleIdlePreview() {
    PowerButtonTheme(darkTheme = false) { FloatingBubble(modifier = Modifier.alpha(IDLE_ALPHA)) }
}

@Preview(name = "Small and large")
@Composable
private fun FloatingBubbleSizesPreview() {
    PowerButtonTheme(darkTheme = false) {
        Row {
            FloatingBubble(size = 48.dp)
            FloatingBubble(size = 64.dp)
        }
    }
}

@Preview(name = "Hint")
@Composable
private fun BubbleHintChipPreview() {
    PowerButtonTheme(darkTheme = false) { BubbleHintChip() }
}
