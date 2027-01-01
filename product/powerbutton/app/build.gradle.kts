import groovy.json.JsonSlurper
import java.util.Properties

plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.lib.hilt)
    alias(libs.plugins.lib.compose)
    alias(libs.plugins.lib.lifecycle)
    alias(libs.plugins.lib.test)
    alias(libs.plugins.convention.android.screenshot)
}

// Release signing comes from environment variables, which .github/workflows/release.yml sets
// from the repository's secrets. Without RELEASE_KEYSTORE_PATH the release build is left unsigned.
fun env(name: String): String? = providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }

fun requireEnv(name: String): String = env(name) ?: error("$name must be set when RELEASE_KEYSTORE_PATH is set")

val releaseKeystorePath = env("RELEASE_KEYSTORE_PATH")

// Firebase and AdMob config for the Play builds. It isn't secret (it ships in the APK), but it stays
// out of this public repo so forks and local builds can't use our Firebase project or ad units.
//
// Firebase: google-services.json from the Firebase console, in this module's folder (git-ignored;
// the release workflow writes it from a secret). There's no Google Services plugin: the four values
// Firebase reads at startup are taken from the file below. Without it Firebase stays uninitialised.
//
// AdMob: environment variables on CI, or the git-ignored play.properties (see play.properties.example).
val playProperties = Properties().apply {
    val file = rootProject.file("play.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun playConfig(name: String): String? = env(name) ?: playProperties.getProperty(name)?.takeIf { it.isNotBlank() }

/** The Firebase values one app needs, from the client entry for [packageName] in google-services.json. */
data class FirebaseConfig(val appId: String, val senderId: String, val apiKey: String, val projectId: String)

val googleServicesJson: Map<*, *>? = providers.fileContents(layout.projectDirectory.file("google-services.json"))
    .asText.orNull?.let { JsonSlurper().parseText(it) as Map<*, *> }

fun firebaseConfig(packageName: String): FirebaseConfig? {
    val json = googleServicesJson ?: return null
    val project = json["project_info"] as Map<*, *>
    val client = (json["client"] as List<*>).map { it as Map<*, *> }.firstOrNull { client ->
        val info = client["client_info"] as Map<*, *>
        (info["android_client_info"] as Map<*, *>)["package_name"] == packageName
    } ?: throw GradleException("google-services.json has no Android app for $packageName; add it in Firebase.")
    return FirebaseConfig(
        appId = (client["client_info"] as Map<*, *>)["mobilesdk_app_id"] as String,
        senderId = project["project_number"] as String,
        apiKey = ((client["api_key"] as List<*>).first() as Map<*, *>)["current_key"] as String,
        projectId = project["project_id"] as String
    )
}

// Google's published test IDs. Debug builds always use them, whatever is configured (AdMob policy).
val testAdmobAppId = "ca-app-pub-3940256099942544~3347511713"
val testBannerId = "ca-app-pub-3940256099942544/9214589741"
val testInterstitialId = "ca-app-pub-3940256099942544/1033173712"

android {
    // compileSdk, minSdk, targetSdk and compileOptions come from convention.android.application
    namespace = "com.nnk.powerbutton"

    defaultConfig {
        applicationId = "com.nnk.powerbutton"
        // Raised by hand for each release; the release workflow checks that its tag is v + versionName.
        versionCode = 1
        versionName = "1.0.0"
        // Overridden per variant below; this default also covers the unit test manifests.
        manifestPlaceholders["admobAppId"] = testAdmobAppId
    }

    // The Play builds get their Firebase and ad IDs as generated string resources.
    buildFeatures {
        resValues = true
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

    // Shared source sets: src/play for both Play builds, src/noAds for the builds without ads.
    sourceSets {
        named("playFree") { res.directories.add("src/play/res") }
        named("playPaid") {
            res.directories.add("src/play/res")
            kotlin.directories.add("src/noAds/java")
        }
        named("fdroid") { kotlin.directories.add("src/noAds/java") }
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

androidComponents {
    onVariants { variant ->
        val flavor = variant.flavorName ?: return@onVariants
        if (flavor == "fdroid") return@onVariants
        fun putString(name: String, value: String) {
            variant.resValues.put(
                variant.makeResValueKey("string", name),
                com.android.build.api.variant.ResValue(value, null)
            )
        }

        val firebase = firebaseConfig(variant.applicationId.get())
        putString("google_app_id", firebase?.appId.orEmpty())
        putString("gcm_defaultSenderId", firebase?.senderId.orEmpty())
        putString("google_api_key", firebase?.apiKey.orEmpty())
        putString("project_id", firebase?.projectId.orEmpty())

        if (flavor != "playFree") return@onVariants
        val isDebug = variant.buildType == "debug"
        val admobAppId = if (isDebug) testAdmobAppId else playConfig("ADMOB_APP_ID")
        val bannerId = if (isDebug) testBannerId else playConfig("ADMOB_BANNER_ID")
        val interstitialId = if (isDebug) testInterstitialId else playConfig("ADMOB_INTERSTITIAL_ID")
        variant.manifestPlaceholders.put("admobAppId", admobAppId ?: testAdmobAppId)
        putString("admob_banner_id", bannerId.orEmpty())
        putString("admob_interstitial_id", interstitialId.orEmpty())

        // A release must never ship without our ad IDs. Compiling and testing still work, so CI
        // and forks can build every variant; only packaging stops.
        if (admobAppId == null || bannerId == null || interstitialId == null) {
            val variantName = variant.name.replaceFirstChar(Char::uppercase)
            val packagingTasks = setOf("package$variantName", "package${variantName}Bundle")
            tasks.matching { it.name in packagingTasks }.configureEach {
                doFirst {
                    throw GradleException(
                        "$variantName needs ADMOB_APP_ID, ADMOB_BANNER_ID and ADMOB_INTERSTITIAL_ID " +
                            "(environment variables or play.properties)."
                    )
                }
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
    testImplementation(testFixtures(projects.core.crashReporting.api))
    implementation(projects.core.designSystem)
    implementation(libs.androidx.core.ktx)
    implementation(projects.core.edition)
    implementation(projects.core.startup)
    implementation(projects.core.ads.api)
    implementation(projects.core.analytics.api)
    implementation(projects.core.crashReporting.api)
    implementation(projects.core.logger)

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

    // Firebase Analytics is only in the Play builds; fdroid binds NoAnalytics.
    "playFreeImplementation"(projects.core.analytics.implementation)
    "playPaidImplementation"(projects.core.analytics.implementation)
    // Crashlytics too, following the same consent; fdroid binds NoCrashReporter.
    "playFreeImplementation"(projects.core.crashReporting.implementation)
    "playPaidImplementation"(projects.core.crashReporting.implementation)

    // Ads (AdMob and UMP) are only in playFree; playPaid and fdroid bind NoAdsController.
    "playFreeImplementation"(projects.core.ads.implementation)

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
