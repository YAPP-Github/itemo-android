package com.ntoy.itemo.feature.login

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ntoy.itemo.core.data.auth.AuthException
import com.ntoy.itemo.core.data.auth.AuthProvider
import com.ntoy.itemo.core.data.auth.AuthRepository
import com.ntoy.itemo.core.data.auth.createAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.SignedOut())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun signIn(provider: AuthProvider, activity: Activity) {
        if (_uiState.value !is LoginUiState.SignedOut) return
        _uiState.value = LoginUiState.Loading(provider)

        viewModelScope.launch {
            repository.signIn(provider, activity)
                .onSuccess { result ->
                    _uiState.value = LoginUiState.SignedIn(result)
                }
                .onFailure { throwable ->
                    _uiState.value = LoginUiState.SignedOut(throwable.toLoginError())
                }
        }
    }

    fun signOut(activity: Activity) {
        val provider = (_uiState.value as? LoginUiState.SignedIn)?.result?.provider ?: return
        viewModelScope.launch {
            // 소셜 SDK 로그아웃이 실패해도 앱의 로그인 상태는 해제한다.
            runCatching { repository.signOut(provider, activity) }
            _uiState.value = LoginUiState.SignedOut()
        }
    }

    // 취소는 사용자가 의도한 동작이라 오류로 표시하지 않는다.
    private fun Throwable.toLoginError(): LoginError? = when (this) {
        is AuthException.Cancelled -> null
        is AuthException.NotConfigured -> LoginError.NOT_CONFIGURED
        is AuthException.NoAccount -> LoginError.NO_ACCOUNT
        else -> LoginError.FAILED
    }

    companion object {
        // 여기도 hilt 들어오면 수정합니다용
        val Factory = viewModelFactory {
            initializer { LoginViewModel(createAuthRepository()) }
        }
    }
}
