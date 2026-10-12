plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.passkeycompass.data"
    compileSdk = 37
    defaultConfig { minSdk = 30 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":domain"))
    testImplementation(kotlin("test"))
    testImplementation(kotlin("test-junit"))
}
