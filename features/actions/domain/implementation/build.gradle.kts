plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.actions.domain.api)
    implementation(projects.features.actions.data.api)
    implementation(projects.core.multiThreading.api)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.features.actions.data.api))
}
