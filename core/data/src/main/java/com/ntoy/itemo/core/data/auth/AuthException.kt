package com.ntoy.itemo.core.data.auth

sealed class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** 사용자가 로그인 창을 닫았다. 오류로 보여 주지 않는다. */
    class Cancelled(val provider: AuthProvider) : AuthException("$provider 로그인이 취소되었습니다.")

    /** 키(GOOGLE_WEB_CLIENT_ID / KAKAO_NATIVE_APP_KEY)가 주입되지 않았다. */
    class NotConfigured(val provider: AuthProvider) : AuthException("$provider 로그인 설정(키)이 없습니다.")

    /** 기기에 로그인 가능한 계정이 없다. */
    class NoAccount(val provider: AuthProvider, cause: Throwable? = null) :
        AuthException("$provider 로그인에 사용할 수 있는 계정이 없습니다.", cause)

    class Failed(val provider: AuthProvider, cause: Throwable? = null) :
        AuthException("$provider 로그인에 실패했습니다.", cause)
}
