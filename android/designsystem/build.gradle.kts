plugins {
    id("commerce.android.library")
}

dependencies {
    api(project(":core:designsystem"))
    api(project(":core:model"))
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.foundation)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
