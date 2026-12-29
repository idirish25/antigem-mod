plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "ai.antigem.analytics"
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(21) }

// Like chat-engine, the Kotlin sources are also usable from a JVM build.
dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.okhttp)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
