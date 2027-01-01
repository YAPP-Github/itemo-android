// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false

    // Firebase & Google Service
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false

    // Code style
    alias(libs.plugins.ktlint) apply false
}

subprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
}

// included build(build-logic)는 루트에서 태스크 이름만으로는 실행되지 않으므로 연결한다.
listOf("ktlintCheck", "ktlintFormat").forEach { name ->
    tasks.register(name) {
        dependsOn(gradle.includedBuild("build-logic").task(":convention:$name"))
    }
}
