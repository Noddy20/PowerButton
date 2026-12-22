plugins {
    alias(libs.plugins.convention.android.feature)
}

dependencies {
    api(projects.features.actions.domain.api)
    implementation(projects.core.designSystem)
}
