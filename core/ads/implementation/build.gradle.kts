plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.compose)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.lifecycle)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.core.ads.api)
    implementation(projects.core.multiThreading.api)
    implementation(projects.core.storage.api)
    implementation(projects.core.analytics.api)
    implementation(projects.core.logger)
    // Proprietary: the app adds this module to playFree only.
    implementation(libs.google.play.services.ads)
    implementation(libs.google.ump)
    testImplementation(testFixtures(projects.core.storage.api))
}
