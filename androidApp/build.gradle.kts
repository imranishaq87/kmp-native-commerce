plugins {
    id("commerce.android.application")
}

dependencies {
    implementation(project(":bootstrap"))
    implementation(project(":android:navigation"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
}
