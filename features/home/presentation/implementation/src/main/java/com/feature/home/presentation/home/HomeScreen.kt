package com.feature.home.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.core.designsystem.compose.PowerButtonTheme
import com.feature.home.presentation.R

/** Placeholder for the home screen (03); its buttons come with the home screen task. */
@Composable
internal fun HomeScreen(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Preview(name = "Light", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenLightPreview() {
    PowerButtonTheme(darkTheme = false) { HomeScreen() }
}

@Preview(name = "Dark", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenDarkPreview() {
    PowerButtonTheme(darkTheme = true) { HomeScreen() }
}
