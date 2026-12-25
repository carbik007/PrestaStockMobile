plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val signingFile = System.getenv("PRESTASTOCK_KEYSTORE_FILE")

android {
    signingConfigs {
        if (!signingFile.isNullOrBlank()) {
            create("githubRelease") {
                storeFile = file(signingFile)
                storePassword = System.getenv("PRESTASTOCK_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PRESTASTOCK_KEY_ALIAS")
                keyPassword = System.getenv("PRESTASTOCK_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") {
            if (!signingFile.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("githubRelease")
            }
        }
    }
    namespace = "cz.prestastock.mobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "cz.prestastock.mobile"
        minSdk = 26
        targetSdk = 35
        versionCode = 62
        versionName = "2.0.21"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
}
