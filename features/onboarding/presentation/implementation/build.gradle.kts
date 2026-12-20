plugins {
    alias(libs.plugins.convention.android.feature)
}

dependencies {
    api(projects.features.onboarding.presentation.api)
    implementation(projects.features.onboarding.domain.api)
}
