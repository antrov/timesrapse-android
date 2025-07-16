plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.antrov.voyeur.configuration")
}

android {
    namespace = "com.antrov.voyeur.feature.launcher"

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Module dependencies
    api(project(":feature:launcher:ui"))
    api(project(":feature:launcher:domain"))
    api(project(":feature:launcher:data"))

    // Coding
    implementation(libs.androidx.core.ktx)

    // UI
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)

    // DI
    implementation(libs.koin.android)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
}