// Android, not JVM: ServiceSessionListener hands the connected AccessibilityService to its listeners.
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.testfixtures)
}
