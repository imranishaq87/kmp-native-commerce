pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "kmp-native-commerce"

include(":core:model")
include(":core:mvi")
include(":core:navigation")
include(":core:designsystem")
include(":core:security")
include(":core:network")
include(":core:database")
include(":bootstrap")
include(":android:designsystem")
include(":android:navigation")
include(":androidApp")

listOf("auth", "catalog", "cart", "wishlist", "checkout", "orders", "profile").forEach { feature ->
    listOf("model", "api", "domain", "data", "presenter").forEach { layer ->
        include(":feature:$feature:$layer")
    }
    include(":android:feature:$feature")
}
