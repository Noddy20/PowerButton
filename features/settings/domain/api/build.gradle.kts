plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.testfixtures)
}

dependencies {
    api(projects.features.actions.domain.api)
    api(projects.features.floatingButton.data.api)
}
