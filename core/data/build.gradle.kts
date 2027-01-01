import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.itemo.android.library)
    alias(libs.plugins.kotlin.serialization)
}

// 키는 루트 local.properties에서 읽는다. (저장소에 커밋 금지)
val localProperties = gradleLocalProperties(rootDir, providers)
val googleWebClientId = checkNotNull(localProperties.getProperty("GOOGLE_WEB_CLIENT_ID")) {
    "local.properties에 GOOGLE_WEB_CLIENT_ID가 없습니다."
}
val devBaseUrl = checkNotNull(localProperties.getProperty("DEV_BASE_URL")) {
    "local.properties에 DEV_BASE_URL이 없습니다."
}
val prodBaseUrl = checkNotNull(localProperties.getProperty("PROD_BASE_URL")) {
    "local.properties에 PROD_BASE_URL이 없습니다."
}

android {
    namespace = "com.ntoy.itemo.core.data"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"$devBaseUrl\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"$prodBaseUrl\"")
        }
    }
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.kotlinx.serialization.json)

    // social login
    implementation(libs.google.id)
    implementation(libs.kakao.user)

    // network
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
}
