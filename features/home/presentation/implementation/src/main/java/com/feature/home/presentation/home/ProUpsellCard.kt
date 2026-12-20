package com.feature.home.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.BorderRadius
import com.core.designsystem.compose.PowerButtonIcons
import com.core.designsystem.compose.PowerButtonTheme
import com.core.designsystem.compose.Spacing
import com.core.designsystem.compose.component.AppButton
import com.feature.home.presentation.R

/** The Pro upsell card under the action grid in the free build (Figma 03 "Pro upsell card"). */
@Composable
internal fun ProUpsellCard(onGetProClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BorderRadius.lg),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.smd),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painter = painterResource(PowerButtonIcons.Star), contentDescription = null)
                Text(
                    text = stringResource(R.string.home_pro_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Text(text = stringResource(R.string.home_pro_body), style = MaterialTheme.typography.bodySmall)
            AppButton(text = stringResource(R.string.home_pro_get), onClick = onGetProClick)
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun ProUpsellCardLightPreview() {
    PowerButtonTheme(darkTheme = false) {
        Surface { ProUpsellCard(onGetProClick = {}, modifier = Modifier.padding(Spacing.md)) }
    }
}

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun ProUpsellCardDarkPreview() {
    PowerButtonTheme(darkTheme = true) {
        Surface { ProUpsellCard(onGetProClick = {}, modifier = Modifier.padding(Spacing.md)) }
    }
}
