plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "es.bgaleralop.galeraaudio"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "es.bgaleralop.galeraaudio"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    base {
        archivesName.set("GaleraAudio-v1.2.0")
    }
    signingConfigs {
        create("release") {
            storeFile = file(
                providers.gradleProperty("GALERA_STORE_FILE").orElse("galera-release.jks").get()
            )
            storePassword = providers.gradleProperty("GALERA_STORE_PASSWORD").orElse("").get()
            keyAlias = providers.gradleProperty("GALERA_KEY_ALIAS").orElse("galear").get()
            keyPassword = providers.gradleProperty("GALERA_KEY_PASSWORD").orElse("").get()
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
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

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.ui)
    // HILT
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.kotlinMetadataJvm)
    implementation(libs.androidx.hilt.navigation.compose)

    // Media3 (ExoPlayer + Session + UI )
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.common)

    // DataStore Preferences
    implementation(libs.androidx.datastore.preferences)

    // Material Icons
    implementation(libs.androidx.compose.material.icons.extended.android)

    // Coroutines & Lifecycle
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    //Coil2
    implementation(libs.coil.compose)

    // Room
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}