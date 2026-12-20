plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.android.screenshot)
}

dependencies {
    api(projects.features.onboarding.presentation.api)
    implementation(projects.features.onboarding.domain.api)
    implementation(projects.core.designSystem)
}
