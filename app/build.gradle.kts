plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "com.school.museum"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.school.museum"
        minSdk = 29
        targetSdk = 34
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
}

dependencies {
    implementation("com.davemorrissey.labs:subsampling-scale-image-view:3.10.0")
    implementation("de.hdodenhof:circleimageview:3.1.0")
    implementation("androidx.activity:activity-ktx:1.9.0") // Downgraded version
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
    implementation(libs.okhttp)
    implementation("com.squareup.okhttp3:logging-interceptor:5.1.0")
    implementation("com.auth0:java-jwt:4.5.0") // Or the latest version
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4") // 请使用最新版本
    // LiveData
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.9.4") // 请使用最新版本
    // Coroutines for viewModelScope
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2") // 请使用最新版本
    // gson
    implementation("com.google.code.gson:gson:2.13.2")
    // MMKV
    implementation("com.tencent:mmkv:1.3.0")
    // Camera
    implementation("androidx.camera:camera-core:1.3.2")
    implementation("androidx.camera:camera-camera2:1.3.2")
    implementation("androidx.camera:camera-lifecycle:1.3.2")
    implementation("androidx.camera:camera-view:1.3.2")
    // Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")

    implementation(libs.androidx.core.ktx)
    implementation("androidx.core:core:1.12.0")
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
