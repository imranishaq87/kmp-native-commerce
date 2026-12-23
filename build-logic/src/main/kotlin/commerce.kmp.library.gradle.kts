plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

val compileSdkValue = providers.gradleProperty("commerce.compileSdk").get().toInt()
val compileSdkMinorValue = providers.gradleProperty("commerce.compileSdkMinor").get().toInt()
val minSdkValue = providers.gradleProperty("commerce.minSdk").get().toInt()
val moduleNamespace = "dev.imranishaq.commerce." + project.path.removePrefix(":").replace(":", ".").replace("-", "")

kotlin {
    android {
        namespace = moduleNamespace
        compileSdk {
            version = release(compileSdkValue) {
                minorApiLevel = compileSdkMinorValue
            }
        }
        minSdk = minSdkValue
    }
    iosArm64()
    iosSimulatorArm64()
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}
