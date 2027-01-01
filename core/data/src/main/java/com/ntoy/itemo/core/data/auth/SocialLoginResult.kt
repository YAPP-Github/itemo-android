package com.ntoy.itemo.core.data.auth

/** 소셜 로그인 시도의 결과. 성공과 실패 모두 값으로 돌려주고, 예외로 던지지 않는다. */
sealed interface SocialLoginResult {

    /**
     * 소셜 로그인 SDK가 돌려준 결과.
     *
     * 아직 자체 서버 연동이 없으므로 SDK 결과를 그대로 담는다.
     * [token]의 종류는 provider마다 다르다. (서버 연동 시 검증 방식이 달라진다)
     * - GOOGLE: Google ID 토큰 (JWT)
     * - KAKAO: 카카오 액세스 토큰
     */
    data class Success(
        val provider: AuthProvider,
        val token: String,
        val displayName: String?,
        val profileImageUrl: String?
    ) : SocialLoginResult {
        // 토큰이 로그에 찍히지 않도록 toString에서 가린다.
        override fun toString(): String = "Success(provider=$provider, displayName=$displayName)"
    }

    sealed interface Failure : SocialLoginResult {
        /** 사용자가 로그인 창을 닫았다. 오류로 보여 주지 않는다. */
        data object Cancelled : Failure

        /** 키(GOOGLE_WEB_CLIENT_ID / KAKAO_NATIVE_APP_KEY)가 주입되지 않았다. */
        data object NotConfigured : Failure

        /** 기기에 로그인 가능한 계정이 없다. */
        data object NoAccount : Failure

        data class Unknown(val cause: Throwable?) : Failure
    }
}
