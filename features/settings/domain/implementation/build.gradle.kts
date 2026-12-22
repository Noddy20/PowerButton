plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.settings.domain.api)
    implementation(projects.features.settings.data.api)
    implementation(projects.features.actions.data.api)
    implementation(projects.features.floatingButton.data.api)
    testImplementation(testFixtures(projects.features.settings.data.api))
    testImplementation(testFixtures(projects.features.actions.data.api))
    testImplementation(testFixtures(projects.features.floatingButton.data.api))
}
