plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.core.analytics.api)
    implementation(projects.core.storage.api)
    implementation(projects.core.edition)
    implementation(projects.core.startup)
    implementation(projects.core.multiThreading.api)
    // Proprietary: the app adds this module to the Play builds only.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.core.analytics.api))
}
