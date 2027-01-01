import task.DownloadFileTask

plugins {
    alias(libs.plugins.itemo.android.library)
}

android {
    namespace = "com.ntoy.itemo.core.cutout"
}

// MagicTouch model(Google, Apache-2.0)
val downloadMagicTouch = tasks.register<DownloadFileTask>(name = "downloadMagicTouch") {
    // 모델 다운로드 경로.
    url = "https://huggingface.co/litert-community/MediaPipe-InteractiveSegmenter-MagicTouch" +
        "/resolve/61de3ef0dcf18e1ad21636bb206439dff5cf516d/interactive_segmentation.task"
    // 모델 파일의 sha256.
    // sha256이 달라져 태스크 실패 시,
    // google drive에서 모델을 다운로드 받거나, model 업데이트를 고려한다.
    sha256 = "38431bc66b883404e8397f74c3579404315b9b52b04a46c6346fe906a7309b03"
    // cutout module 내의 assset dir에 추가.
    destination = layout.projectDirectory.file("src/main/assets/magic_touch.task")
}
tasks.named("preBuild") { dependsOn(downloadMagicTouch) }

dependencies {
    // - subject segmentation library
    implementation(libs.mediapipe.tasks.vision)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
}
