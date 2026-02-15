import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.byteutility.dev.ips"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.byteutility.dev.ips"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

//    kotlin {
//        sourceSets {
//            getByName("main") {
//                kotlin.exclude("**/AccelSensorDetector.kt")
//            }
//        }
//    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.google.material)
    //implementation(libs.core)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation("com.google.ar:core:1.52.0")
    implementation("io.github.sceneview:arsceneview:2.3.3")
//    implementation("io.github.sceneview:arsceneview:2.2.1")
//    implementation(platform("com.google.firebase:firebase-bom:34.9.0"))
//    implementation("com.google.firebase:firebase-firestore")
//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
//    implementation("org.jetbrains.kotlinx:kotlinx-metadata-jvm:0.9.0")
//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.1")
//    implementation ("com.google.android.gms:play-services-auth:21.5.0")
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore.ktx)

}