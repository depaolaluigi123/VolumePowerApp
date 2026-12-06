plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// CI (.github/workflows/build.yml): versionName from the tag with
// -PappVersionName=X. Without it the build behaves as before.
val ciVersionName: String? = findProperty("appVersionName")?.toString()?.takeIf { it.isNotBlank() }

android {
    namespace = "com.volumepower.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.volumepower.app"
        minSdk = 28
        targetSdk = 34
        versionCode = 1
        versionName = ciVersionName ?: "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.media:media:1.7.0")
}
