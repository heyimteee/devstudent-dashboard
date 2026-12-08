// Dashboard app module (integration point). Maintained by the integrator.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.devstudent.dashboard"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.devstudent.dashboard"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // Required because the feature modules use it (java.time below Android 8).
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // Feature modules - each one exposes a single <Feature>Main() composable.
    implementation(project(":surya-github-trends"))
    implementation(project(":reina-weather-conditions"))
    implementation(project(":putra-tech-news"))
    implementation(project(":candra-password-analyzer"))
    implementation(project(":andry-holiday-countdown"))
    implementation(project(":tristan-focus-time-analysis"))
    implementation(project(":salma-exchange-rate"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
