plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.lib.hilt)
    alias(libs.plugins.lib.compose)
    alias(libs.plugins.lib.lifecycle)
    alias(libs.plugins.lib.test)
    alias(libs.plugins.convention.android.screenshot)
}

// Release signing and versioning come from environment variables, which
// .github/workflows/release.yml sets from the repository's secrets. Without
// RELEASE_KEYSTORE_PATH the release build is left unsigned.
fun env(name: String): String? = providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }

fun requireEnv(name: String): String = env(name) ?: error("$name must be set when RELEASE_KEYSTORE_PATH is set")

val releaseKeystorePath = env("RELEASE_KEYSTORE_PATH")

android {
    // compileSdk, minSdk, targetSdk and compileOptions come from convention.android.application
    namespace = "com.nnk.powerbutton"

    defaultConfig {
        applicationId = "com.nnk.powerbutton"
        versionCode = env("VERSION_CODE")?.toInt() ?: 1
        versionName = env("VERSION_NAME") ?: "1.0"
    }

    signingConfigs {
        if (releaseKeystorePath != null) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = requireEnv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = requireEnv("RELEASE_KEY_ALIAS")
                keyPassword = requireEnv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    // One APK per store. playFree: ads, Firebase. playPaid: no ads, Firebase, every
    // entry point. fdroid: no proprietary SDKs and no INTERNET.
    flavorDimensions += "distribution"
    productFlavors {
        create("playFree") {
            dimension = "distribution"
        }
        create("playPaid") {
            dimension = "distribution"
            applicationIdSuffix = ".pro"
            // Android Studio's default: the variant with every entry point.
            isDefault = true
        }
        create("fdroid") {
            dimension = "distribution"
        }
    }

    buildTypes {
        release {
            if (releaseKeystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
}

// Screenshots are recorded for one variant, so the image set stays single and
// `./gradlew recordRoborazziDebug` (and verify, compare) keeps working at the root.
listOf("record", "verify", "compare").forEach { action ->
    tasks.register("${action}RoborazziDebug") {
        group = "verification"
        dependsOn("${action}RoborazziPlayPaidDebug")
    }
}

dependencies {
    implementation(projects.core.designSystem)
    implementation(libs.androidx.core.ktx)
    implementation(projects.core.edition)
    implementation(projects.core.startup)

    implementation(projects.core.multiThreading.implementation)
    implementation(projects.core.storage.implementation)
    implementation(projects.features.actions.data.implementation)
    implementation(projects.features.actions.domain.implementation)
    implementation(projects.features.onboarding.data.implementation)
    implementation(projects.features.onboarding.domain.implementation)
    implementation(projects.features.settings.data.implementation)
    implementation(projects.features.settings.domain.implementation)
    implementation(projects.features.settings.presentation.implementation)
    implementation(projects.features.home.presentation.implementation)
    implementation(projects.features.onboarding.presentation.implementation)

    // The floating button, tiles and widget are only in playPaid and fdroid; playFree binds
    // stand-ins for their contracts in its own source set.
    implementation(projects.features.floatingButton.data.api)
    "playPaidImplementation"(projects.features.floatingButton.data.implementation)
    "fdroidImplementation"(projects.features.floatingButton.data.implementation)
    "playPaidImplementation"(projects.features.floatingButton.presentation.implementation)
    "fdroidImplementation"(projects.features.floatingButton.presentation.implementation)
    "playPaidImplementation"(projects.features.quickSettings.presentation.implementation)
    "fdroidImplementation"(projects.features.quickSettings.presentation.implementation)
    "playPaidImplementation"(projects.features.widget.presentation.implementation)
    "fdroidImplementation"(projects.features.widget.presentation.implementation)
}
