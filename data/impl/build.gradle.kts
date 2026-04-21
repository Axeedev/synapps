plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    id("com.google.dagger.hilt.android")
    kotlin("plugin.serialization") version "2.3.0"
}

android {
    namespace = "com.example.impl"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
}

dependencies {

    implementation(project(":data:api"))
    ksp(libs.androidx.hilt.compiler.v120)
    implementation(project(":domain"))
    implementation(project(":presentation"))
    api(libs.logging.interceptor)
    api(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    api(libs.androidx.room.runtime)
    api(libs.javax.inject)
    api(libs.assisted.inject.annotations.dagger2)
    api(libs.androidx.hilt.work)
    api(libs.hilt.android)
    api(libs.javax.inject)
    api(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    api(libs.retrofit)
    api(libs.kotlinx.serialization.json)
    api(libs.converter.kotlinx.serialization)
    api(libs.androidx.datastore.preferences)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}