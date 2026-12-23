plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

val compileSdkValue = providers.gradleProperty("commerce.compileSdk").get().toInt()
val compileSdkMinorValue = providers.gradleProperty("commerce.compileSdkMinor").get().toInt()
val minSdkValue = providers.gradleProperty("commerce.minSdk").get().toInt()
val moduleNamespace = "dev.imranishaq.commerce." + project.path.removePrefix(":").replace(":", ".").replace("-", "")

android {
    namespace = moduleNamespace
    compileSdk = compileSdkValue
    compileSdkMinor = compileSdkMinorValue
    defaultConfig {
        minSdk = minSdkValue
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
