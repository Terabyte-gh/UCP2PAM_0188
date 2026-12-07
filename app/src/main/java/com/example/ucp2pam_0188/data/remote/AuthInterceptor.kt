package com.example.ucp2pam_0188.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: () -> String?,
    private val onUnauthorized: () -> Unit
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isPublicAuthRoute = isAuthEndpoint(original.url.pathSegments)

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        val token = if (isPublicAuthRoute) null else tokenProvider()?.takeIf { it.isNotBlank() }
        if (token != null) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if (!isPublicAuthRoute && token != null && (response.code == 401 || response.code == 403)) {
            onUnauthorized()
        }

        return response
    }

    private fun isAuthEndpoint(segments: List<String>): Boolean {
        val authIndex = segments.indexOf("auth")
        if (authIndex == -1 || authIndex + 1 >= segments.size) return false
        val action = segments[authIndex + 1]
        return action == "login" || action == "register"
    }
}
