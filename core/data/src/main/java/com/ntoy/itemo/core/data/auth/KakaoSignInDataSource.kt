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
internal class KakaoSignInDataSource : SocialAuthDataSource {

    override val provider = AuthProvider.KAKAO

    override suspend fun signIn(activity: Activity): SocialLoginResult {
        if (!isConfigured()) return SocialLoginResult.Failure.NotConfigured

        return try {
            val token = login(activity)
            // 프로필은 없어도 로그인은 성공으로 본다. (동의 항목에 따라 비어 있을 수 있다)
            val profile = runCatching { fetchProfile() }.getOrNull()
            SocialLoginResult.Success(
                provider = provider,
                token = token.accessToken,
                displayName = profile?.first,
                profileImageUrl = profile?.second
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClientError) {
            if (e.reason == ClientErrorCause.Cancelled) {
                SocialLoginResult.Failure.Cancelled
            } else {
                SocialLoginResult.Failure.Unknown(e)
            }
        } catch (e: Exception) {
            SocialLoginResult.Failure.Unknown(e)
        }
    }

    override suspend fun signOut(activity: Activity) {
        if (!isConfigured()) return
        suspendCancellableCoroutine { continuation ->
            // 토큰이 이미 만료돼 error가 와도 로컬 토큰은 지워지므로 결과는 무시한다.
            UserApiClient.instance.logout { continuation.resume(Unit) }
        }
    }

    private suspend fun login(activity: Activity): OAuthToken {
        val client = UserApiClient.instance
        if (client.isKakaoTalkLoginAvailable(activity)) {
            try {
                return awaitToken { callback ->
                    client.loginWithKakaoTalk(activity, callback = callback)
                }
            } catch (e: ClientError) {
                // 톡에서 사용자가 직접 취소한 경우에는 웹 로그인으로 넘어가지 않는다.
                if (e.reason == ClientErrorCause.Cancelled) throw e
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 그 외 오류(톡 미연결 등)는 카카오계정 로그인으로 폴백한다.
            }
        }
        return awaitToken { callback ->
            client.loginWithKakaoAccount(activity, callback = callback)
        }
    }

    private suspend fun awaitToken(start: ((OAuthToken?, Throwable?) -> Unit) -> Unit): OAuthToken =
        suspendCancellableCoroutine { continuation ->
            start { token, error ->
                when {
                    error != null -> continuation.resumeWithException(error)
                    token != null -> continuation.resume(token)
                    else -> continuation.resumeWithException(
                        IllegalStateException("카카오 토큰이 비어 있습니다.")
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
}
