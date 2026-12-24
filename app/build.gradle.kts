import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.itemo.android.application)
    alias(libs.plugins.itemo.android.compose)

    // Firebase & Google Service
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// 키는 루트 local.properties에서 읽는다. (저장소에 커밋 금지)
val localProperties = gradleLocalProperties(rootDir, providers)
val kakaoNativeAppKey = checkNotNull(localProperties.getProperty("KAKAO_NATIVE_APP_KEY")) {
    "local.properties에 KAKAO_NATIVE_APP_KEY가 없습니다."
}

android {
    namespace = "com.ntoy.itemo"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.ntoy.itemo"
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "KAKAO_NATIVE_APP_KEY", "\"$kakaoNativeAppKey\"")
        // AuthCodeHandlerActivity의 커스텀 URL 스킴(kakao{앱 키})에 사용한다.
        manifestPlaceholders["kakaoNativeAppKey"] = kakaoNativeAppKey

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
}

dependencies {
    implementation(project(":feature"))
    implementation(project(":core:designsystem"))
    implementation(libs.kakao.user)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Firebase Crashlytics & Analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
}
