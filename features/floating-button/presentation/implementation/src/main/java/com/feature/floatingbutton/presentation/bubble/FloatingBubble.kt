package com.feature.floatingbutton.presentation.bubble

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.feature.floatingbutton.presentation.R

/** The collapsed floating button: a primary circle with the power glyph. */
@Composable
internal fun FloatingBubble(modifier: Modifier = Modifier) {
    // The padding leaves room for the shadow inside the wrap-content window.
    Box(modifier = modifier.padding(Spacing.sm)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 6.dp,
            modifier = Modifier.size(BUBBLE_SIZE)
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

private val BUBBLE_SIZE = 56.dp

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
