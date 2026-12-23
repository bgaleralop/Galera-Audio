package es.bgaleralop.galeraaudio.domain.repository

import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz para acceder a las canciones almacenadas en el dispositivo.
 */
interface AudioRepository {
    fun observeTracks(source: AudioSource? = null) : Flow<List<AudioTrack>>
    suspend fun refreshTracks(): Result<Unit>
    suspend fun getTrackById(id: String): AudioTrack?
}

