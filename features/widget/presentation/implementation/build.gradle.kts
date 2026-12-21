plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.widget.presentation.api)
    implementation(projects.features.actions.domain.api)
    implementation(projects.features.actions.presentation.api)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    debugImplementation(libs.androidx.glance.appwidget.preview)
    debugImplementation(libs.androidx.glance.preview)
}
