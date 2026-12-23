plugins {
    id("commerce.kmp.library")
}

kotlin {
    android {
        withHostTest {}
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":feature:orders:domain"))
            api(project(":feature:orders:model"))
            api(project(":core:mvi"))
            api(project(":core:model"))
            implementation(project(":core:navigation"))
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
