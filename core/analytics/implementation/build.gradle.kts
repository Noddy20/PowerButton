plugins {
    alias(libs.plugins.convention.implementation)
}

dependencies {
    api(projects.core.analytics.api)
    // Proprietary: the app adds this module to the Play builds only.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
}
