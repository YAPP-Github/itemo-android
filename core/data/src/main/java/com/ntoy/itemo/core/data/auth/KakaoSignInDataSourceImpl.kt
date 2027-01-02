package com.ntoy.itemo.core.data.auth

import android.app.Activity
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.KakaoSdk
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * 카카오 로그인. 카카오톡이 설치되어 있으면 톡으로, 아니면(또는 톡 로그인이 실패하면) 카카오계정(웹)으로 로그인한다.
 *
 * SDK 초기화(KakaoSdk.init)와 네이티브 앱 키는 :app 모듈의 Application이 담당한다.
 */
internal class KakaoSignInDataSourceImpl : SocialAuthDataSource {

    override val provider = AuthProvider.KAKAO

    override suspend fun signIn(activity: Activity): SocialLoginResult {
        if (!isConfigured()) return SocialLoginResult.Failure.NotConfigured

        return runCatching { requestLogin(activity) }
            .getOrElse { it.toFailure() }
    }

    override suspend fun signOut(activity: Activity) {
        if (!isConfigured()) return
        suspendCancellableCoroutine { continuation ->
            // 토큰이 이미 만료돼 error가 와도 로컬 토큰은 지워지므로 결과는 무시한다.
            UserApiClient.instance.logout { continuation.resume(Unit) }
        }
    }

    private suspend fun requestLogin(activity: Activity): SocialLoginResult.Success {
        val token = login(activity)
        // ID 토큰은 카카오 콘솔에서 OpenID Connect를 활성화해야 발급된다. 꺼져 있으면 null이다.
        val idToken = checkNotNull(token.idToken) { ID_TOKEN_MISSING_MESSAGE }
        // 프로필은 없어도 로그인은 성공으로 본다. (동의 항목에 따라 비어 있을 수 있다)
        val profile = runCatching { fetchProfile() }.getOrNull()
        return SocialLoginResult.Success(
            provider = provider,
            token = idToken,
            displayName = profile?.first,
            profileImageUrl = profile?.second
        )
    }

    /** 카카오톡이 있으면 톡으로, 톡 로그인이 (취소 외의 이유로) 실패하면 카카오계정(웹)으로 로그인한다. */
    private suspend fun login(activity: Activity): OAuthToken {
        val client = UserApiClient.instance
        if (client.isKakaoTalkLoginAvailable(activity)) {
            val tokenResult = runCatching {
                awaitToken { callback -> client.loginWithKakaoTalk(activity, callback = callback) }
            }

            tokenResult
                .onSuccess { return it }
                // 사용자가 직접 취소했거나 코루틴이 취소된 경우에는 웹 로그인으로 넘어가지 않는다.
                .onFailure { if (it is CancellationException || it.isUserCancel) throw it }
        }

        return awaitToken { callback ->
            client.loginWithKakaoAccount(activity, callback = callback)
        }
    }

    /** runCatching은 코루틴 취소까지 잡으므로 취소만 다시 던진다. */
    private fun Throwable.toFailure(): SocialLoginResult.Failure = when {
        this is CancellationException -> throw this
        isUserCancel -> SocialLoginResult.Failure.Cancelled
        else -> SocialLoginResult.Failure.Unknown(this)
    }

    private val Throwable.isUserCancel: Boolean
        get() = this is ClientError && reason == ClientErrorCause.Cancelled

    private suspend fun awaitToken(start: ((OAuthToken?, Throwable?) -> Unit) -> Unit): OAuthToken =
        suspendCancellableCoroutine { continuation ->
            start { token, error ->
                when {
                    error != null -> continuation.resumeWithException(error)
                    token != null -> continuation.resume(token)
                    else -> continuation.resumeWithException(
                        IllegalStateException(TOKEN_EMPTY_MESSAGE)
                    )
                }
            }
        }

    /** (닉네임, 프로필 이미지 URL) */
    private suspend fun fetchProfile(): Pair<String?, String?> =
        suspendCancellableCoroutine { continuation ->
            UserApiClient.instance.me { user, error ->
                if (error != null) {
                    continuation.resumeWithException(error)
                } else {
                    val profile = user?.kakaoAccount?.profile
                    continuation.resume(profile?.nickname to profile?.thumbnailImageUrl)
                }
            }
        }

    // Application에서 KakaoSdk.init이 호출되지 않았으면(키 없음) appKey 접근이 예외를 던진다.
    private fun isConfigured(): Boolean = runCatching { KakaoSdk.appKey }.isSuccess

    private companion object {
        const val TOKEN_EMPTY_MESSAGE = "카카오 토큰이 비어 있습니다."
        const val ID_TOKEN_MISSING_MESSAGE =
            "카카오 ID 토큰이 없습니다. 카카오 개발자 콘솔에서 OpenID Connect 활성화를 확인하세요."
    }
}
