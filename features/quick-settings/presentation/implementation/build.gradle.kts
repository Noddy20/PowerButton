plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.quickSettings.presentation.api)
    implementation(projects.features.actions.domain.api)
    implementation(projects.features.actions.presentation.api)
    implementation(projects.core.multiThreading.api)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.features.actions.domain.api))
}
