plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.testfixtures)
}

dependencies {
    api(libs.datastore.core)
    api(libs.room)
}
