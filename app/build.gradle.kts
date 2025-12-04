plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.bt.owm"
    // Using direct integer version for consistency
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bt.owm"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        // Keeping Java 11
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    // --- Core AndroidX & Compose Libraries ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.material3)
    // Removed: libs.androidx.compose.foundation.layout (usually included transitively)
    // Removed: libs.androidx.compiler (handled by plugin)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.ui)

    // --- Networking (Retrofit) ---
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // --- Google Maps & Location ---
    // Explicit Maps SDK (Keep this or play.services.maps, not both)
    // Note: If 'libs.play.services.maps' in your catalog is older, keep this line.
    // I'm assuming the libs catalog entry is also recent, so let's stick to the catalog for clarity:
    // implementation("com.google.android.gms:play-services-maps:18.2.0")

    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)
    implementation(libs.play.services.drive) // Kept, assuming it's required for your app logic

    // Maps Compose Library
    implementation("com.google.maps.android:maps-compose:3.1.0")

    // --- Dependency Conflict Fixes ---
    // FIX for runtime crash (NoClassDefFoundError: ListenableFuture) caused by ProfileInstaller/Concurrent Futures.
    implementation("androidx.concurrent:concurrent-futures:1.1.0")

    // --- Testing ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// The configurations.all exclusion block must be REMOVED/COMMENTED OUT,
// as it was hiding the ListenableFuture class needed at runtime.