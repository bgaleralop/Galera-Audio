package es.bgaleralop.galeraaudio.data.repository

import es.bgaleralop.galeraaudio.data.local.AppLocalAudioDataSource
import es.bgaleralop.galeraaudio.data.local.MediaStoreAudioDataSource
import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Combina los dos local datasource en un único MutableStateFlow para mostrar la musica disponible.
 */
class AudioRepositoryImpl @Inject constructor(
    private val mediaStoreDataSource: MediaStoreAudioDataSource,
    private val appLocalDataSource: AppLocalAudioDataSource
) : AudioRepository {
    private val tracksFlow = MutableStateFlow<List<AudioTrack>>(emptyList())

    override fun observeTracks(source: AudioSource?): Flow<List<AudioTrack>> =
        tracksFlow.map { tracks ->
            if (source == null) tracks else tracks.filter { it.source == source }
        }

    override suspend fun refreshTracks(): Result<Unit> = runCatching {
        val publicTracks = mediaStoreDataSource.scanPublicMusic()
        val localTracks = appLocalDataSource.scanAppLocalMusic()
        tracksFlow.value = (publicTracks + localTracks)
            .sortedBy { it.title.lowercase() }
    }

    override suspend fun getTrackById(id: String): AudioTrack? {
        return tracksFlow.value.firstOrNull { it.id == id }
    }
}