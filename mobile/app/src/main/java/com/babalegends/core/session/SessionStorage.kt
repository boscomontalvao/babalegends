package com.babalegends.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SessionStorage.DATASTORE_NAME,
)

/**
 * Persists and exposes the JWT session token using Preferences DataStore.
 */
@Singleton
class SessionStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore: DataStore<Preferences> = context.sessionDataStore

    private val accessTokenFlow: Flow<String?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[ACCESS_TOKEN_KEY]?.takeIf { it.isNotBlank() }
        }

    val isAuthenticated: Flow<Boolean> = accessTokenFlow
        .map { it != null }
        .distinctUntilChanged()

    suspend fun getAccessToken(): String? = accessTokenFlow.first()

    /**
     * Reads the token synchronously on the calling OkHttp worker thread so requests never
     * depart before DataStore has finished its initial disk read.
     */
    fun readAccessTokenBlocking(): String? = runBlocking { getAccessToken() }

    suspend fun saveAccessToken(token: String) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = token
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
        }
    }

    fun clearSessionBlocking() = runBlocking { clearSession() }

    companion object {
        internal const val DATASTORE_NAME = "babalegends_session"
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    }
}
