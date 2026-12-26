package es.bgaleralop.galeraaudio.data.local.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    /**
     * Devuelve un Flow de objetos conteniendo los id-nombre-nCanciones
     * por playlist.
     */
    @Query(
        """
        SELECT p.id, p.name, COUNT(pt.trackId) AS trackCount
        FROM playlists p
        LEFT JOIN playlist_tracks pt ON p.id = pt.playlistId
        GROUP BY p.id
        ORDER BY p.createdAt DESC
    """
    )
    fun observePlaylistsWithCount(): Flow<List<PlaylistWithTracksIds>>

    /**
     * Devuelve los id de las canciones de una playlist especifica.
     */
    @Query(
        """
        SELECT trackId FROM playlist_tracks
        WHERE playlistId = :playlistId
        ORDER BY position ASC, addedAt ASC
    """
    )
    fun observeTrackIdsForPlaylist(playlistId: String): Flow<List<String>>

    /**
     * Devuelve los id de las playlists en las que se encuentra una canción.
     */
    @Query("SELECT playlistId FROM playlist_tracks WHERE trackId = :trackId")
    fun observePlaylistIdsForTrack(trackId: String): Flow<List<String>>

    /**
     * Añade una playlist
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    /**
     * Elimina una playlist.
     * Esto no elimina las canciones contenidas.
     */
    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    /**
     * Añade una cancion a una playlist.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTrackToPlaylist(crossRef: PlaylistTrackCrossRef)

    /**
     * Crea una playlist y le añade una cancion.
     */
    @Transaction
    suspend fun insertPlaylistAndAddTrack(
        playlist: PlaylistEntity,
        crossRef: PlaylistTrackCrossRef
    ) {
        insertPlaylist(playlist)
        addTrackToPlaylist(crossRef)
    }

    /**
     * Elimina un cancion de una playlist.
     */
    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String)

    /**
     * Elimina una cancion de todas las playlist.
     * Generalmente se ejecuta al eliminar una canción de la biblioteca.
     */
    @Query("DELETE FROM playlist_tracks WHERE trackId = :trackId")
    suspend fun removeTrackFromAllPlaylist(trackId: String)

    /**
     * Actualiza las canciones de las distintas playlists al hacer una lectura
     * de la biblioteca.
     */
    @Query("DELETE FROM playlist_tracks WHERE trackId NOT IN (:validTrackIds)")
    suspend fun pruneMissingTracks(validTrackIds: List<String>)
}