package com.example.ucp2pam_0188.data.repository

import com.example.ucp2pam_0188.data.local.TokenManager
import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.model.LoginRequest
import com.example.ucp2pam_0188.data.model.RegisterRequest
import com.example.ucp2pam_0188.data.model.UserDto
import com.example.ucp2pam_0188.data.model.UserSession
import com.example.ucp2pam_0188.data.model.safeApiCall
import com.example.ucp2pam_0188.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val sessionFlow: Flow<UserSession?> = tokenManager.sessionFlow
    val sessionExpiredFlow: SharedFlow<Unit> = tokenManager.sessionExpiredFlow

    suspend fun login(email: String, password: String): ApiResult<UserSession> {
        val cleanEmail = email.trim()
        val result = safeApiCall(
            call = { apiService.login(LoginRequest(email = cleanEmail, password = password)) },
            messageOf = { it.message },
            transform = { body ->
                if (body.token.isBlank()) {
                    null
                } else {
                    UserSession(
                        token = body.token,
                        userId = body.user.id,
                        username = body.user.username,
                        email = body.user.email ?: cleanEmail
                    )
                }
            }
        )

        if (result is ApiResult.Success) {
            tokenManager.saveSession(result.data)
        }
        return result
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<UserDto> {
        val request = RegisterRequest(
            username = username.trim(),
            email = email.trim(),
            password = password
        )
        return safeApiCall(
            call = { apiService.register(request) },
            messageOf = { it.message },
            transform = { it.data }
        )
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
