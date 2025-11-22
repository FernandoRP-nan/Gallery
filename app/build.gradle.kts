// app/build.gradle.kts

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    kotlin("kapt")
}

android {
    namespace = "mx.nancrow.gallery"
    compileSdk = 36

    defaultConfig {
        applicationId = "mx.nancrow.gallery"
        minSdk = 30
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

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}
configurations.all {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin" &&
            requested.name.startsWith("kotlin-stdlib")
        ) {
            useVersion("1.9.23")
            because("Alinear kotlin-stdlib con la versión del compilador (1.9.23)")
        }
    }
}


dependencies {
    // ----------------------------
    // CORE BÁSICO
    // ----------------------------
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material3)
    // ----------------------------
    // JETPACK COMPOSE
    // ----------------------------
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    debugImplementation(libs.compose.ui.tooling)

    // ----------------------------
    // COMPOSE NAVIGATION
    // ----------------------------
    implementation(libs.androidx.navigation.compose)

    // ----------------------------
    // VIEWMODEL + LIFECYCLE
    // ----------------------------
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // ----------------------------
    // COIL – PARA IMÁGENES
    // ----------------------------
    implementation(libs.coil.compose)

    // ----------------------------
    // COROUTINES
    // ----------------------------
    implementation(libs.coroutines.android)

    // ----------------------------
    // TESTING
    // ----------------------------
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.compose.ui.test)

    // ----------------------------
    // HILT
    // ----------------------------
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // Para hiltViewModel en Compose
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.material)


    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)

    implementation (libs.androidx.paging.runtime.ktx)
    implementation (libs.androidx.paging.compose)
}
