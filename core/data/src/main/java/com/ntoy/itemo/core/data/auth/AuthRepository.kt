package com.ntoy.itemo.core.data.auth

import android.app.Activity
import com.ntoy.itemo.core.data.BuildConfig

interface AuthRepository {
    /**
     * [provider]의 로그인 UI를 띄우고 결과를 돌려준다.
     * 실패는 예외가 아니라 [SocialLoginResult.Failure]로 돌려준다. (코루틴 취소는 그대로 전파된다)
     *
     * 두 SDK 모두 로그인 화면을 띄우려면 Activity가 필요하다.
     */
    suspend fun signIn(provider: AuthProvider, activity: Activity): SocialLoginResult

    suspend fun signOut(provider: AuthProvider, activity: Activity)
}

/** Hilt 들어오면 그때 수정하겠습니다요! */
fun createAuthRepository(): AuthRepository = AuthRepositoryImpl(
    dataSources = listOf(
        GoogleSignInDataSourceImpl(webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID),
        KakaoSignInDataSourceImpl()
    )
)
