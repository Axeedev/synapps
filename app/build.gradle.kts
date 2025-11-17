plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.example.synapps"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.synapps"
        minSdk = 26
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

    implementation(project(":domain"))
    implementation(project(":presentation"))
    implementation(project(":data"))
    //room
    //hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    //retrofit
    //coil
    //nav
    implementation(libs.androidx.navigation.compose)
    //splash
    implementation(libs.androidx.core.splashscreen)
    //worker

    implementation(libs.androidx.room.runtime)

    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.converter.kotlinx.serialization)
    implementation(libs.androidx.hilt.work)
    // When using Kotlin.
    //datastore


    testImplementation(libs.junit.junit)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation (libs.squareup.leakcanary.android)
    debugImplementation(libs.androidx.ui.test.manifest)

}