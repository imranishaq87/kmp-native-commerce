plugins {
    id("commerce.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        withHostTest {}
    }
    // The database module links SQLite for its own tests only.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { it.binaries.getTest("DEBUG").linkerOpts("-lsqlite3") }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:checkout:api"))
            implementation(project(":feature:checkout:model"))
            implementation(project(":core:network"))
            implementation(project(":core:security"))
            implementation(project(":core:database"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.sqldelight.runtime)
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        iosTest.dependencies {
            implementation(libs.sqldelight.native)
        }
    }
}
