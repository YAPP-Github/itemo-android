package com.ntoy.itemo.core.data.auth

import android.app.Activity
import kotlin.coroutines.cancellation.CancellationException

internal class DefaultAuthRepository(dataSources: List<SocialAuthDataSource>) : AuthRepository {

    private val dataSources = dataSources.associateBy { it.provider }

    override suspend fun signIn(provider: AuthProvider, activity: Activity): SocialLoginResult =
        try {
            dataSourceOf(provider).signIn(activity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SocialLoginResult.Failure.Unknown(e)
        }

    override suspend fun signOut(provider: AuthProvider, activity: Activity) {
        dataSourceOf(provider).signOut(activity)
    }

    private fun dataSourceOf(provider: AuthProvider): SocialAuthDataSource =
        checkNotNull(dataSources[provider]) { "$provider 데이터 소스가 등록되지 않았습니다." }
}
