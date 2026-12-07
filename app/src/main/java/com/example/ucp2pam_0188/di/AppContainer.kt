package com.example.ucp2pam_0188.di

import android.content.Context
import com.example.ucp2pam_0188.BuildConfig
import com.example.ucp2pam_0188.data.local.TokenManager
import com.example.ucp2pam_0188.data.remote.ApiService
import com.example.ucp2pam_0188.data.remote.RetrofitClient
import com.example.ucp2pam_0188.data.repository.AuthRepository
import com.example.ucp2pam_0188.data.repository.HewanRepository

class AppContainer(context: Context) {
    val tokenManager: TokenManager by lazy {
        TokenManager.create(context)
    }

    val apiService: ApiService by lazy {
        RetrofitClient.createApiService(
            baseUrl = BuildConfig.BASE_URL,
            tokenProvider = tokenManager::getTokenSync,
            onUnauthorized = tokenManager::onUnauthorized,
            isDebug = BuildConfig.DEBUG
        )
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenManager)
    }

    val hewanRepository: HewanRepository by lazy {
        HewanRepository(apiService)
    }
}
