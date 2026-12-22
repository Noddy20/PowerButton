plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.core.crashReporting.api)
    implementation(projects.core.analytics.api)
    implementation(projects.core.startup)
    implementation(projects.core.multiThreading.api)
    // Proprietary: the app adds this module to the Play builds only.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    testImplementation(projects.core.testUtils)
    testImplementation(testFixtures(projects.core.analytics.api))
}
