plugins {
    alias(libs.plugins.itemo.android.library)
    alias(libs.plugins.itemo.android.compose)
}

android {
    namespace = "com.ntoy.itemo.feature"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))
}
