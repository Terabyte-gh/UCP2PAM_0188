package com.example.ucp2pam_0188.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ucp2pam_0188.data.model.UserSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.IOException

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ternakku_session"
)

class TokenManager(
    private val dataStore: DataStore<Preferences>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var cacheLoaded: Boolean = false

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredFlow: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    val sessionFlow: Flow<UserSession?> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            val token = prefs[KEY_TOKEN]
            cachedToken = token
            cacheLoaded = true
            if (token.isNullOrBlank()) {
                null
            } else {
                UserSession(
                    token = token,
                    userId = prefs[KEY_USER_ID].orEmpty(),
                    username = prefs[KEY_USERNAME].orEmpty(),
                    email = prefs[KEY_EMAIL].orEmpty()
                )
            }
        }

    fun getTokenSync(): String? {
        if (cacheLoaded) return cachedToken
        // OkHttp memanggil interceptor di background thread, aman membaca cold-start sekali
        val token = runBlocking(Dispatchers.IO) {
            runCatching { dataStore.data.first()[KEY_TOKEN] }.getOrNull()
        }
        cachedToken = token
        cacheLoaded = true
        return token
    }

    suspend fun saveSession(session: UserSession) {
        cachedToken = session.token
        cacheLoaded = true
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = session.token
            prefs[KEY_USER_ID] = session.userId
            prefs[KEY_USERNAME] = session.username
            prefs[KEY_EMAIL] = session.email
        }
    }

    suspend fun clearSession() {
        cachedToken = null
        cacheLoaded = true
        dataStore.edit { it.clear() }
    }

    fun onUnauthorized() {
        val hadToken = !cachedToken.isNullOrBlank()
        cachedToken = null
        cacheLoaded = true
        scope.launch {
            runCatching { dataStore.edit { it.clear() } }
            if (hadToken) _sessionExpired.tryEmit(Unit)
        }
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")

        fun create(context: Context): TokenManager =
            TokenManager(context.applicationContext.sessionDataStore)
    }
}
