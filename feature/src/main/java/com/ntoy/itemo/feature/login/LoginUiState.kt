package com.ntoy.itemo.feature.login

import com.ntoy.itemo.core.data.auth.AuthProvider
import com.ntoy.itemo.core.data.auth.SocialLoginResult

sealed interface LoginUiState {
    /** 로그인 전. 직전 시도가 실패했다면 [error]에 사유가 담긴다. */
    data class SignedOut(val error: LoginError? = null) : LoginUiState

    data class Loading(val provider: AuthProvider) : LoginUiState

    data class SignedIn(val result: SocialLoginResult.Success) : LoginUiState
}
