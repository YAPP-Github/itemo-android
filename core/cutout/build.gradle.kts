plugins {
    alias(libs.plugins.itemo.android.library)
}

android {
    namespace = "com.ntoy.itemo.core.cutout"
}

dependencies {
    // - subject segmentation library
    implementation(libs.mediapipe.tasks.vision)

    implementation(libs.kotlinx.coroutines.android)
}
