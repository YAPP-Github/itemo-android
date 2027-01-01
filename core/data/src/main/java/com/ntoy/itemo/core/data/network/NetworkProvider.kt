package com.ntoy.itemo.core.data.network

import com.ntoy.itemo.core.data.BuildConfig
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * 서버 API용 Retrofit을 하나만 만들어 공유한다.
 * 매번 새로 만들면 커넥션 풀과 스레드 풀도 그때마다 새로 생긴다.
 */
internal object NetworkProvider {

    /**
     * 30초 동안 진행되지 않으면 Fail로 처리한다.
     */
    private const val TIMEOUT_SECONDS = 30L
    private const val JSON_MEDIA_TYPE = "application/json"

    // Json Converter.
    val json = Json {
        // 우리 class에 없는 field가 와도 무시한다.
        // - 서버가 response에 field 추가 시 실패하지 않게 하기 위함.
        ignoreUnknownKeys = true
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(createOkHttpClient())
            // json converter 추가.
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE.toMediaType()))
            .build()
    }

    private fun createOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            // timeout 설정.
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        // Debug 환경이면 logger를 추가한다.
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(createLoggingInterceptor())
        }

        return builder.build()
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC)
}
