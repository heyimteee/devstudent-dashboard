// ============================================================================
// Password Entropy Analyzer - feature module owned by Candra
// ============================================================================
// This build file belongs to Candra. You MAY add the dependencies your feature
// needs at the bottom of the `dependencies` block (Retrofit, Room, etc. are
// already declared in gradle/libs.versions.toml, so prefer `libs.xxx`).
//
// Do NOT remove the baseline dependencies or change `namespace`, otherwise the
// dashboard (:app) will no longer be able to open your feature.
// ============================================================================

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    // Need Room? Uncomment the line below (and see the Room deps further down).
    // alias(libs.plugins.ksp)
}

android {
    namespace = "com.devstudent.feature.passwordanalyzer"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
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
    // ---- Baseline (shared by every feature, do not remove) ----------------
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // ---- Your feature's own dependencies (add what you need) -------------
    // Network (Retrofit + Gson):
    // implementation(libs.retrofit)
    // implementation(libs.retrofit.converter.gson)
    // implementation(libs.okhttp.logging.interceptor)
    //
    // Local database (Room) - also uncomment `alias(libs.plugins.ksp)` above:
    // implementation(libs.androidx.room.runtime)
    // implementation(libs.androidx.room.ktx)
    // ksp(libs.androidx.room.compiler)
}
