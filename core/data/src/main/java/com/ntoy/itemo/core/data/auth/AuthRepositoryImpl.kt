package com.ntoy.itemo.core.data.auth

import android.app.Activity
import kotlin.coroutines.cancellation.CancellationException

internal class AuthRepositoryImpl(dataSources: List<SocialAuthDataSource>) : AuthRepository {

    private val dataSources = dataSources.associateBy { it.provider }

    override suspend fun signIn(provider: AuthProvider, activity: Activity): SocialLoginResult =
        runCatching { dataSourceOf(provider).signIn(activity) }
            .getOrElse {
                if (it is CancellationException) throw it else SocialLoginResult.Failure.Unknown(it)
            }

    override suspend fun signOut(provider: AuthProvider, activity: Activity) {
        dataSourceOf(provider).signOut(activity)
    }

    private fun dataSourceOf(provider: AuthProvider): SocialAuthDataSource =
        checkNotNull(dataSources[provider]) { dataSourceNotRegistered(provider) }

    private companion object {
        fun dataSourceNotRegistered(provider: AuthProvider) = "$provider 데이터 소스가 등록되지 않았습니다."
    }
}
