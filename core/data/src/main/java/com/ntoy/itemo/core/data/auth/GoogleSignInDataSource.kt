package com.ntoy.itemo.core.data.auth

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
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
 * [webClientId]는 Google Cloud의 "웹 애플리케이션" OAuth 클라이언트 ID다. Android 클라이언트 ID가 아니다.
 * Android 클라이언트(패키지명 + SHA-1)는 콘솔에 따로 등록되어 있어야 한다.
 */
internal class GoogleSignInDataSource(private val webClientId: String) : SocialAuthDataSource {

    override val provider = AuthProvider.GOOGLE

    override suspend fun signIn(activity: Activity): SocialLoginResult {
        if (webClientId.isBlank()) return SocialLoginResult.Failure.NotConfigured

        return try {
            parseGoogleIdToken(requestCredential(activity)).toSuccess()
        } catch (e: GetCredentialCancellationException) {
            SocialLoginResult.Failure.Cancelled
        } catch (e: NoCredentialException) {
            SocialLoginResult.Failure.NoAccount
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SocialLoginResult.Failure.Unknown(e)
        }
    }

    /** 기기에 저장된 자격 증명 상태를 지운다. 다음 로그인 때 계정 선택이 다시 뜬다. */
    override suspend fun signOut(activity: Activity) {
        CredentialManager.create(activity).clearCredentialState(ClearCredentialStateRequest())
    }

    /** Credential Manager 로그인 UI를 띄우고 선택된 자격 증명을 받는다. */
    private suspend fun requestCredential(activity: Activity): Credential {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
            .build()

        return CredentialManager.create(activity).getCredential(activity, request).credential
    }

    private fun parseGoogleIdToken(credential: Credential): GoogleIdTokenCredential {
        val isGoogleIdToken = credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        check(isGoogleIdToken) { "Google ID 토큰 자격 증명이 아닙니다: ${credential.type}" }

        return GoogleIdTokenCredential.createFrom(credential.data)
    }

    private fun GoogleIdTokenCredential.toSuccess() = SocialLoginResult.Success(
        provider = provider,
        token = idToken,
        displayName = displayName,
        profileImageUrl = profilePictureUri?.toString()
    )
}
