package es.bgaleralop.galeraaudio.domain.repository

import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz para manejar las preferencias de la app.
 */
interface PreferencesRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    fun observeLastSession(): Flow<PlaybackSession>
    suspend fun saveLastSession(session: PlaybackSession)
}