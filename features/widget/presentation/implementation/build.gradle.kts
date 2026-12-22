plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.widget.presentation.api)
    implementation(projects.features.actions.domain.api)
    implementation(projects.features.actions.presentation.api)
    implementation(projects.features.settings.domain.api)
    implementation(projects.core.multiThreading.api)
    implementation(projects.core.startup)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    debugImplementation(libs.androidx.glance.appwidget.preview)
    debugImplementation(libs.androidx.glance.preview)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.features.settings.domain.api))
    testImplementation(testFixtures(projects.features.actions.domain.api))
}
