package com.ntoy.itemo.core.data.auth

import android.app.Activity

/** 소셜 로그인 SDK 하나를 감싼 데이터 소스. provider마다 구현체가 하나씩 있다. */
internal interface SocialAuthDataSource {
    val provider: AuthProvider

    /** 실패는 [SocialLoginResult.Failure]로 돌려준다. (코루틴 취소만 예외로 전파한다) */
    suspend fun signIn(activity: Activity): SocialLoginResult

    suspend fun signOut(activity: Activity)
}
