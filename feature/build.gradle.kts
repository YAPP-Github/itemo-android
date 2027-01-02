plugins {
    alias(libs.plugins.itemo.android.library)
    alias(libs.plugins.itemo.android.compose)
}

android {
    namespace = "com.ntoy.itemo.feature"
}

dependencies {
    implementation(project(":core:cutout"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
