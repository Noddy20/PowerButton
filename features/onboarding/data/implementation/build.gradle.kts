plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.onboarding.data.api)
    implementation(projects.core.storage.api)
    testImplementation(testFixtures(projects.core.storage.api))
}
