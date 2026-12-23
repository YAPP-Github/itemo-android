plugins {
    alias(libs.plugins.itemo.android.library)
}

android {
    namespace = "com.ntoy.itemo.core.data"
}

dependencies {
    implementation(project(":core:common"))
}
