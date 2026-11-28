plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ARC (H4): no signing in the build. assembleRelease produces app-release-unsigned.apk; signing is a separate,
// offline step (apksigner, key from ARC Vault) followed by apksigner verify against the pinned certificate.
// There is no fallback to the debug key.

android {
    namespace = "net.oxog.phonebox.deskpanel"
    compileSdk = 35
    buildToolsVersion = "35.0.0" // ARC (M11): pinned build-tools

    defaultConfig {
        applicationId = "net.oxog.phonebox.deskpanel"
        minSdk = 28 // ARC (M10): Android 9; no v1-only signature (Janus) or old task hijacking. Upstream: 21
        targetSdk = 35
        versionCode = 53
        versionName = "0.9.32"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = null // ARC (H4): release stays unsigned
        }
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        // Unsupported framework calls can crash old phones before the panel opens.
        fatal += "NewApi"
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
    implementation("androidx.webkit:webkit:1.12.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("junit:junit:4.13.2")
    // android.jar's org.json is a stub on the JVM; the real one lets the unit tests build and read JSON
    testImplementation("org.json:json:20240303")
}
