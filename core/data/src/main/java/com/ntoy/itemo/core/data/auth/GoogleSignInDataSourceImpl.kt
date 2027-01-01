package com.ntoy.itemo.core.data.auth

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlin.coroutines.cancellation.CancellationException

/**
 * Credential Manager 기반 "Google로 로그인".
 *
 * 로그인 버튼을 누르는 흐름이라 [GetSignInWithGoogleOption]을 쓴다.
 * (앱 시작 시 자동 로그인 흐름이면 GetGoogleIdOption)
 *
 * [webClientId]는 Google Cloud의 "웹 애플리케이션" OAuth 클라이언트 ID다.
 * Android 클라이언트 ID가 아니다. Android 클라이언트(패키지명 + SHA-1)는 콘솔에 따로 등록되어 있어야 한다.
 */
internal class GoogleSignInDataSourceImpl(private val webClientId: String) : SocialAuthDataSource {

    override val provider = AuthProvider.GOOGLE

    override suspend fun signIn(activity: Activity): SocialLoginResult {
        if (webClientId.isBlank()) return SocialLoginResult.Failure.NotConfigured

        return runCatching { requestGoogleIdToken(activity).toSuccess() }
            .getOrElse { it.toFailure() }
    }

    /** 기기에 저장된 자격 증명 상태를 지운다. 다음 로그인 때 계정 선택이 다시 뜬다. */
    override suspend fun signOut(activity: Activity) {
        CredentialManager.create(activity).clearCredentialState(ClearCredentialStateRequest())
    }

    /** Credential Manager 로그인 UI를 띄우고, 선택된 계정의 Google ID 토큰을 받는다. */
    private suspend fun requestGoogleIdToken(activity: Activity): GoogleIdTokenCredential {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
            .build()
        val credentialManager = CredentialManager.create(activity)
        val credential = credentialManager.getCredential(activity, request).credential

        check(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) { notGoogleIdTokenMessage(credential.type) }

        return GoogleIdTokenCredential.createFrom(credential.data)
    }

    private fun GoogleIdTokenCredential.toSuccess() = SocialLoginResult.Success(
        provider = provider,
        token = idToken,
        displayName = displayName,
        profileImageUrl = profilePictureUri?.toString()
    )

    /** runCatching은 코루틴 취소까지 잡으므로 취소만 다시 던진다. */
    private fun Throwable.toFailure(): SocialLoginResult.Failure = when (this) {
        is CancellationException -> throw this
        is GetCredentialCancellationException -> SocialLoginResult.Failure.Cancelled
        is NoCredentialException -> SocialLoginResult.Failure.NoAccount
        else -> SocialLoginResult.Failure.Unknown(this)
    }

    private companion object {
        fun notGoogleIdTokenMessage(type: String) = "Google ID 토큰 자격 증명이 아닙니다: $type"
    }
}
