plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.android.screenshot)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.floatingButton.presentation.api)
    implementation(projects.features.floatingButton.data.api)
    implementation(projects.features.actions.data.api)
    implementation(projects.core.architecture.presentation.api)
    implementation(projects.core.designSystem)
    implementation(projects.core.multiThreading.api)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.features.floatingButton.data.api))
}
