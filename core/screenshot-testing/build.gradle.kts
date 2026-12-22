plugins {
    alias(libs.plugins.convention.android.library)
}

dependencies {
    implementation(libs.roborazzi)
    implementation(libs.roborazzi.compose.preview.scanner.support)
    implementation(libs.composable.preview.scanner)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui.test.junit4)
}
