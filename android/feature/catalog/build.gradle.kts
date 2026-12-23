plugins {
    id("commerce.android.library")
}

dependencies {
    implementation(project(":feature:catalog:presenter"))
    implementation(project(":feature:catalog:model"))
    implementation(project(":bootstrap"))
    implementation(project(":android:designsystem"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.core)
}
