plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.android.screenshot)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.floatingButton.presentation.api)
    implementation(projects.features.floatingButton.data.api)
    implementation(projects.features.actions.data.api)
    implementation(projects.features.actions.domain.api)
    implementation(projects.features.actions.presentation.api)
    implementation(projects.features.settings.domain.api)
    implementation(projects.core.architecture.presentation.api)
    implementation(projects.core.designSystem)
    implementation(projects.core.multiThreading.api)
    implementation(projects.core.logger)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.features.floatingButton.data.api))
    testImplementation(testFixtures(projects.features.actions.domain.api))
    testImplementation(testFixtures(projects.features.settings.domain.api))
}
