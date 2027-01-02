package com.ntoy.itemo.feature.login

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ntoy.itemo.core.data.auth.AuthProvider
import com.ntoy.itemo.feature.R

@Composable
fun LoginRoute(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current.findActivity()

    LoginScreen(
        uiState = uiState,
        onGoogleClick = { viewModel.signIn(AuthProvider.GOOGLE, activity) },
        onKakaoClick = { viewModel.signIn(AuthProvider.KAKAO, activity) },
        onSignOutClick = { viewModel.signOut(activity) },
        modifier = modifier
    )
}

@Composable
internal fun LoginScreen(
    uiState: LoginUiState,
    onGoogleClick: () -> Unit,
    onKakaoClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.displaySmall
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(48.dp))

        when (uiState) {
            is LoginUiState.SignedIn -> SignedInContent(uiState.result.displayName, onSignOutClick)
            is LoginUiState.Loading -> LoginButtons(uiState.provider, onGoogleClick, onKakaoClick)
            is LoginUiState.SignedOut -> {
                LoginButtons(null, onGoogleClick, onKakaoClick)
                uiState.error?.let { ErrorText(it) }
            }
        }
    }
}

@Composable
private fun SignedInContent(displayName: String?, onSignOutClick: () -> Unit) {
    Text(
        text = displayName?.let { stringResource(R.string.login_signed_in, it) }
            ?: stringResource(R.string.login_signed_in_no_name),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(24.dp))
    OutlinedButton(onClick = onSignOutClick, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.login_sign_out))
    }
}

/** [loadingProvider]가 null이 아니면 해당 버튼에 로딩을 표시하고 두 버튼 모두 비활성화한다. */
@Composable
private fun LoginButtons(
    loadingProvider: AuthProvider?,
    onGoogleClick: () -> Unit,
    onKakaoClick: () -> Unit
) {
    val enabled = loadingProvider == null
    LoginButton(
        text = stringResource(R.string.login_with_google),
        loading = loadingProvider == AuthProvider.GOOGLE,
        enabled = enabled,
        onClick = onGoogleClick
    )
    Spacer(Modifier.height(12.dp))
    // 카카오 브랜드 가이드: 배경 #FEE500, 글자 검정 85%.
    LoginButton(
        text = stringResource(R.string.login_with_kakao),
        loading = loadingProvider == AuthProvider.KAKAO,
        enabled = enabled,
        onClick = onKakaoClick,
        containerColor = Color(0xFFFEE500),
        contentColor = Color.Black.copy(alpha = 0.85f)
    )
}

@Composable
private fun ErrorText(error: LoginError) {
    Spacer(Modifier.height(24.dp))
    Text(
        text = stringResource(error.messageRes()),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun LoginButton(
    text: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f)
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
        } else {
            Text(text)
        }
    }
}

private fun LoginError.messageRes(): Int = when (this) {
    LoginError.NOT_CONFIGURED -> R.string.login_error_not_configured
    LoginError.NO_ACCOUNT -> R.string.login_error_no_account
    LoginError.FAILED -> R.string.login_error_failed
}

private const val ACTIVITY_REQUIRED_MESSAGE = "LoginRoute는 Activity 안에서 사용해야 합니다."

private fun Context.findActivity(): Activity {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    error(ACTIVITY_REQUIRED_MESSAGE)
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    MaterialTheme {
        LoginScreen(
            uiState = LoginUiState.SignedOut(),
            onGoogleClick = {},
            onKakaoClick = {},
            onSignOutClick = {}
        )
    }
}
