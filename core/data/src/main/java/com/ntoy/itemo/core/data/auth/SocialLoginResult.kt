package com.ntoy.itemo.core.data.auth

/** 소셜 로그인 시도의 결과. 성공과 실패 모두 값으로 돌려주고, 예외로 던지지 않는다. */
sealed interface SocialLoginResult {

    /**
     * 소셜 로그인 SDK가 돌려준 결과.
     *
     * 아직 자체 서버 연동이 없으므로 SDK 결과를 그대로 담는다.
     * [token]은 provider가 발급한 ID 토큰(JWT)이다. 서버 연동 시 서명으로 검증한다.
     * 카카오는 콘솔에서 OpenID Connect를 활성화해야 발급된다.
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
