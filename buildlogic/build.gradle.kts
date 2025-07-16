import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.antrov.voyeur"

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

repositories {
    google()
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("moduleConfigurationPlugin") {
            id = "com.antrov.voyeur.configuration"
            implementationClass = "com.antrov.voyeur.configuration.ModuleConfigurationPlugin"
        }
    }
}

dependencies {
    implementation("com.android.tools.build:gradle:${libs.versions.agp.get()}")
    implementation(libs.kotlin.gradle.plugin)
}