plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("com.antrov.voyeur.configuration")
}

android {
    namespace = "com.antrov.voyeur.feature.launcher.domain"
}

dependencies {
    // Coding
    implementation(libs.androidx.core.ktx)

    // DI
    implementation(libs.koin.android)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
}