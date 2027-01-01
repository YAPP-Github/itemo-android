package com.ntoy.itemo

import android.app.Application
import com.kakao.sdk.common.KakaoSdk

class ItemoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        setupKakaoSdk()
    }

    private fun setupKakaoSdk() {
        // 키가 비어 있으면 초기화하지 않는다. (로그인 시도 시 "앱 키 누락"으로 안내)
        if (BuildConfig.KAKAO_NATIVE_APP_KEY.isNotBlank()) {
            KakaoSdk.init(this, BuildConfig.KAKAO_NATIVE_APP_KEY)
        }
    }
}
