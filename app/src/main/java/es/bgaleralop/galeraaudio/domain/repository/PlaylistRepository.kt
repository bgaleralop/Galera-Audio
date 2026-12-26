package es.bgaleralop.galeraaudio.domain.repository

import es.bgaleralop.galeraaudio.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    /**
     * Observa el listado de playlists
     */
    fun observePlaylists(): Flow<List<Playlist>>

    /**
     * Observa los distintos tracks de una playlist.
     */
    fun observeTrackIdsForPlaylist(playlistId: String): Flow<List<String>>

    /**
     * Observa las distintas playlists a las que pertenece un track.
     */
    fun observePlaylistIdsForTrack(trackId: String): Flow<List<String>>

    /**
     * Crea una playlist.
     */
    suspend fun createPlaylist(name: String): Result<Playlist>

    /**
     * Elimina una playlist.
     */
    suspend fun deletePlaylist(playlistId: String): Result<Unit>

    /**
     * Añade un track a una playlist.
     */
    suspend fun addTrackToPlaylist(playlistId: String, trackId: String): Result<Unit>

    /**
     * Elimina un track de una playlist.
     */
    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String): Result<Unit>

    /**
     * Crea una playlist y le añade un track.
     */
    suspend fun createPlaylistAndAddTrack(name: String, trackId: String): Result<Playlist>

    /**
     * Actualiza las playlist ante eliminaciones de tracks en la biblioteca no controladas.
     */
    suspend fun pruneMissingTracks(validTrackIds: List<String>)
}