package com.babalegends.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.teamRevealDataStore: DataStore<Preferences> by preferencesDataStore(
    name = TeamRevealStorage.DATASTORE_NAME,
)

/**
 * Persists per-user and per-match team IDs signatures indicating completed team reveals.
 */
@Singleton
class TeamRevealStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore: DataStore<Preferences> = context.teamRevealDataStore

    fun observeRevealedSignature(userId: String, matchId: String): Flow<String?> {
        val preferenceKey = revealedKey(userId = userId, matchId = matchId)
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                preferences[preferenceKey]?.takeIf { it.isNotEmpty() }
            }
            .distinctUntilChanged()
    }

    suspend fun saveRevealedSignature(
        userId: String,
        matchId: String,
        teamIds: Collection<String>,
    ) {
        val signature = buildTeamIdsSignature(teamIds)
        if (signature.isEmpty()) return

        val preferenceKey = revealedKey(userId = userId, matchId = matchId)
        withContext(NonCancellable) {
            dataStore.edit { preferences ->
                preferences[preferenceKey] = signature
            }
        }
    }

    private fun buildTeamIdsSignature(teamIds: Collection<String>): String =
        teamIds
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .sorted()
            .joinToString(SIGNATURE_SEPARATOR)

    private fun revealedKey(userId: String, matchId: String): Preferences.Key<String> =
        stringPreferencesKey("${KEY_PREFIX}${userId}_$matchId")

    companion object {
        internal const val DATASTORE_NAME = "babalegends_team_reveal"
        private const val KEY_PREFIX = "revealed_teams_"
        private const val SIGNATURE_SEPARATOR = ","
    }
}
