plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "puech.moussat.netchess"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.kxkomega_alt.chess"
        minSdk = 26
        targetSdk = 36
        versionCode = 300
        versionName = "2.10.0"
    }

    // Release signing: values come from the environment (scripts/release.sh reads the
    // password from the macOS Keychain). Without them the release APK is left unsigned.
    val ksPath = System.getenv("CHESS_KEYSTORE")
    signingConfigs {
        if (ksPath != null) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = System.getenv("CHESS_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("CHESS_KEY_ALIAS") ?: "chess"
                keyPassword = System.getenv("CHESS_KEY_PASSWORD") ?: System.getenv("CHESS_KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (ksPath != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }
}

dependencies {
    constraints { implementation("androidx.core:core-ktx:1.16.0"); implementation("androidx.core:core:1.16.0") }
    implementation(project(":engine"))
    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
}
