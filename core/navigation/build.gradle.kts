plugins {
    id("commerce.kmp.library")
}

kotlin {
    android {
        withHostTest {}
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:security"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
