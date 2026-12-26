package es.bgaleralop.galeraaudio.data.repository

import es.bgaleralop.galeraaudio.data.local.db.PlaylistDao
import es.bgaleralop.galeraaudio.data.local.db.PlaylistEntity
import es.bgaleralop.galeraaudio.data.local.db.PlaylistTrackCrossRef
import es.bgaleralop.galeraaudio.domain.model.Playlist
import es.bgaleralop.galeraaudio.domain.repository.PlaylistRepository
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Implementación para manejar el acceso a la base de datos de Room
 */
class PlaylistRepositoryRoomImpl @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {
    override fun observePlaylists(): Flow<List<Playlist>> {
        return playlistDao.observePlaylistsWithCount()
            .map { rows ->
                rows.map { row ->
                    Playlist(
                        id = row.id,
                        name = row.name,
                        trackCount = row.trackCount
                    )
                }
            }
            .flowOn(Dispatchers.IO)
    }

    override fun observeTrackIdsForPlaylist(playlistId: String): Flow<List<String>> {
        return playlistDao.observeTrackIdsForPlaylist(playlistId)
            .flowOn(Dispatchers.IO)
    }

    override fun observePlaylistIdsForTrack(trackId: String): Flow<List<String>> {
        return playlistDao.observePlaylistIdsForTrack(trackId)
            .flowOn(Dispatchers.IO)
    }

    override suspend fun createPlaylist(name: String): Result<Playlist> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanName = name.cleanName()
                require(cleanName.isNotEmpty()) { "El nombre de la lista no puede estar vacío." }

                val now = System.currentTimeMillis()
                val entity = PlaylistEntity(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    createdAt = now
                )

                playlistDao.insertPlaylist(entity)

                Playlist(id = entity.id, name = entity.name, trackCount = 0)
            }
        }


    override suspend fun deletePlaylist(playlistId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                playlistDao.deletePlaylist(playlistId)
            }
        }

    override suspend fun addTrackToPlaylist(
        playlistId: String,
        trackId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            playlistDao.addTrackToPlaylist(
                PlaylistTrackCrossRef(
                    playlistId = playlistId,
                    trackId = trackId,
                    addedAt = System.currentTimeMillis(),
                    position = 0
                )
            )
        }
    }

    override suspend fun removeTrackFromPlaylist(
        playlistId: String,
        trackId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            playlistDao.removeTrackFromPlaylist(
                playlistId = playlistId,
                trackId = trackId
            )
        }
    }

    override suspend fun createPlaylistAndAddTrack(
        name: String,
        trackId: String
    ): Result<Playlist> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanName = name.cleanName()
            require(cleanName.isNotEmpty()) { "El nombre de la playlist no puede estar vacío." }
            val now = System.currentTimeMillis()
            val playlistId = UUID.randomUUID().toString()
            val entity = PlaylistEntity(
                id = playlistId,
                name = cleanName,
                createdAt = now
            )

            val crossRef = PlaylistTrackCrossRef(
                playlistId = playlistId,
                trackId = trackId,
                addedAt = now,
                position = 0
            )

            playlistDao.insertPlaylistAndAddTrack(entity, crossRef)
            Playlist(id = entity.id, name = entity.name, trackCount = 1)
        }
    }

    override suspend fun pruneMissingTracks(validTrackIds: List<String>) {
        withContext(Dispatchers.IO) {
            //Nos aseguramos de que llega una lista no vacía para evitar malfuncionamiento.
            if (validTrackIds.isEmpty()) return@withContext
            playlistDao.pruneMissingTracks(validTrackIds)
        }
    }

    fun String.cleanName() = trim()
}