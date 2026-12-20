plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.actions.data.api)
    implementation(projects.core.logger)
    implementation(projects.core.storage.api)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.features.actions.data.api))
}
