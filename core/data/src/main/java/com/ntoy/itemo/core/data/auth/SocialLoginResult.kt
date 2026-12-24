package com.ntoy.itemo.core.data.auth

/**
 * 소셜 로그인 SDK가 돌려준 결과.
 *
 * 아직 자체 서버 연동이 없으므로 SDK 결과를 그대로 담는다.
 * [token]의 종류는 provider마다 다르다. (서버 연동 시 검증 방식이 달라진다)
 * - GOOGLE: Google ID 토큰 (JWT)
 * - KAKAO: 카카오 액세스 토큰
 */
data class SocialLoginResult(
    val provider: AuthProvider,
    val token: String,
    val displayName: String?,
    val profileImageUrl: String?
) {
    // 토큰이 로그에 찍히지 않도록 toString에서 가린다.
    override fun toString(): String =
        "SocialLoginResult(provider=$provider, displayName=$displayName)"
}
