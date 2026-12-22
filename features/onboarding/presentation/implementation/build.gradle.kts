plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.android.screenshot)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.onboarding.presentation.api)
    implementation(projects.features.onboarding.domain.api)
    implementation(projects.features.home.presentation.api)
    implementation(projects.features.actions.domain.api)
    implementation(projects.core.architecture.presentation.api)
    implementation(projects.core.designSystem)
    implementation(projects.core.analytics.api)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.core.analytics.api))
    testImplementation(testFixtures(projects.features.onboarding.domain.api))
    testImplementation(testFixtures(projects.features.actions.domain.api))
}
