plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.network)
    alias(libs.plugins.lib.coroutines)
}

android {
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }

    buildFeatures {
        buildConfig = true
    }
    buildTypes {
        release {
            isMinifyEnabled = ProjectConfig.IS_MINIFY_ENABLED_FOR_RELEASE
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(projects.core.ktx.kotlinKtx)
    api(projects.core.networkClient.api)
}
