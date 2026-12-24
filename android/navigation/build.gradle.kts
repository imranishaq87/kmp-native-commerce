plugins {
    id("commerce.android.library")
}

dependencies {
    api(project(":core:navigation"))
    api(project(":bootstrap"))
    implementation(project(":android:designsystem"))
    implementation(project(":android:feature:auth"))
    implementation(project(":android:feature:catalog"))
    implementation(project(":android:feature:cart"))
    implementation(project(":android:feature:wishlist"))
    implementation(project(":android:feature:checkout"))
    implementation(project(":android:feature:orders"))
    implementation(project(":android:feature:profile"))
    implementation(project(":feature:catalog:model"))
    implementation(project(":feature:cart:presenter"))
    implementation(project(":feature:wishlist:presenter"))
    implementation(project(":core:security"))
    implementation(project(":core:model"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.core)
}
