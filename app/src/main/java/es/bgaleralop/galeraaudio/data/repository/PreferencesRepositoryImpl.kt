package es.bgaleralop.galeraaudio.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


val Context.dataStore by preferencesDataStore(name = "galera_audio_prefs")

/**
 * Se encarga de la persistencia y lectura en las preferencias de la app.
 */
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_TRACK_ID = stringPreferencesKey("last_track_id")
        val LAST_URI_STRING = stringPreferencesKey("last_uri_string")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
    }

    override fun observeThemeMode(): Flow<ThemeMode> {
        return context.dataStore.data.map { preferences ->
            preferences[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode.name
        }
    }

    override fun observeLastSession(): Flow<PlaybackSession> {
        return context.dataStore.data.map { preferencers ->
            PlaybackSession(
                trackId = preferencers[Keys.LAST_TRACK_ID],
                uriString = preferencers[Keys.LAST_URI_STRING],
                positionMs = preferencers[Keys.LAST_POSITION_MS] ?: 0L
            )
        }
    }

    override suspend fun saveLastSession(session: PlaybackSession) {
        context.dataStore.edit { preferences ->
            if (session.trackId != null) preferences[Keys.LAST_TRACK_ID] = session.trackId
            else preferences.remove(Keys.LAST_TRACK_ID)

            if (session.uriString != null) preferences[Keys.LAST_URI_STRING] = session.uriString
            else preferences.remove(Keys.LAST_URI_STRING)

            preferences[Keys.LAST_POSITION_MS] = session.positionMs.coerceAtLeast(0L)
        }
    }

}