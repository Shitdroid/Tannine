plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.shidroid.tannine"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.shidroid.tannine"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing. Set TANNINE_KEYSTORE, TANNINE_KEYSTORE_PASSWORD, TANNINE_KEY_ALIAS and
    // TANNINE_KEY_PASSWORD as Gradle properties or environment variables. Without a keystore,
    // release builds use the debug key.
    val releaseKeystore = providers.gradleProperty("TANNINE_KEYSTORE")
        .orElse(providers.environmentVariable("TANNINE_KEYSTORE"))
        .orNull
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = providers.gradleProperty("TANNINE_KEYSTORE_PASSWORD")
                    .orElse(providers.environmentVariable("TANNINE_KEYSTORE_PASSWORD")).orNull
                keyAlias = providers.gradleProperty("TANNINE_KEY_ALIAS")
                    .orElse(providers.environmentVariable("TANNINE_KEY_ALIAS")).orNull
                keyPassword = providers.gradleProperty("TANNINE_KEY_PASSWORD")
                    .orElse(providers.environmentVariable("TANNINE_KEY_PASSWORD")).orNull
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            signingConfig = if (releaseKeystore != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.material.kolor)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}