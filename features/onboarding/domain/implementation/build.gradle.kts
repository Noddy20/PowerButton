plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.onboarding.domain.api)
    implementation(projects.features.onboarding.data.api)
    testImplementation(testFixtures(projects.features.onboarding.data.api))
}
