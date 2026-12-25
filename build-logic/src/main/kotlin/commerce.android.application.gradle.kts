plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val compileSdkValue = providers.gradleProperty("commerce.compileSdk").get().toInt()
val compileSdkMinorValue = providers.gradleProperty("commerce.compileSdkMinor").get().toInt()
val minSdkValue = providers.gradleProperty("commerce.minSdk").get().toInt()
val targetSdkValue = providers.gradleProperty("commerce.targetSdk").get().toInt()
val applicationIdValue = providers.gradleProperty("commerce.applicationId").get()
val namespaceValue = providers.gradleProperty("commerce.namespace").get()

android {
    namespace = namespaceValue
    compileSdk = compileSdkValue
    compileSdkMinor = compileSdkMinorValue
    defaultConfig {
        applicationId = applicationIdValue
        minSdk = minSdkValue
        targetSdk = targetSdkValue
        versionCode = 1
        versionName = "0.1.0"
    }
    buildTypes {
        release {
            // The libraries ship the keep rules they need. The app adds none.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
