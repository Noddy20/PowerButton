plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.actions.data.api)
    implementation(projects.core.logger)
    testImplementation(projects.core.testUtils)
}
