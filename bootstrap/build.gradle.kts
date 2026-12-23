plugins {
    id("commerce.kmp.library")
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "CommerceKit"
            isStatic = true
            export(project(":core:model"))
            export(project(":core:mvi"))
            export(project(":core:navigation"))
            export(project(":core:security"))
            export(project(":core:designsystem"))
            export(project(":feature:catalog:model"))
            export(project(":feature:cart:model"))
            export(project(":feature:wishlist:model"))
            export(project(":feature:auth:presenter"))
            export(project(":feature:catalog:presenter"))
            export(project(":feature:cart:presenter"))
            export(project(":feature:wishlist:presenter"))
            export(project(":feature:checkout:presenter"))
            export(project(":feature:orders:presenter"))
            export(project(":feature:profile:presenter"))
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:mvi"))
            api(project(":core:navigation"))
            api(project(":core:security"))
            api(project(":core:designsystem"))
            api(project(":feature:catalog:model"))
            api(project(":feature:cart:model"))
            api(project(":feature:wishlist:model"))
            api(project(":feature:auth:presenter"))
            api(project(":feature:catalog:presenter"))
            api(project(":feature:cart:presenter"))
            api(project(":feature:wishlist:presenter"))
            api(project(":feature:checkout:presenter"))
            api(project(":feature:orders:presenter"))
            api(project(":feature:profile:presenter"))
            implementation(project(":core:network"))
            implementation(project(":core:database"))
            implementation(project(":feature:auth:domain"))
            implementation(project(":feature:auth:data"))
            implementation(project(":feature:catalog:domain"))
            implementation(project(":feature:catalog:data"))
            implementation(project(":feature:cart:domain"))
            implementation(project(":feature:cart:data"))
            implementation(project(":feature:wishlist:domain"))
            implementation(project(":feature:wishlist:data"))
            implementation(project(":feature:checkout:domain"))
            implementation(project(":feature:checkout:data"))
            implementation(project(":feature:orders:domain"))
            implementation(project(":feature:orders:data"))
            implementation(project(":feature:profile:domain"))
            implementation(project(":feature:profile:data"))
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
