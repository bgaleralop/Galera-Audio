package es.bgaleralop.galeraaudio.data.repository

import es.bgaleralop.galeraaudio.data.local.datasource.AppLocalAudioDataSource
import es.bgaleralop.galeraaudio.data.local.datasource.ArtworkCacheDataSource
import es.bgaleralop.galeraaudio.data.local.datasource.MediaStoreAudioDataSource
import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.repository.AudioRepository
import es.bgaleralop.galeraaudio.domain.usecase.PruneTracksUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

/**
 * Combina los dos local datasource en un único MutableStateFlow para mostrar la musica disponible.
 */
class AudioRepositoryImpl @Inject constructor(
    private val mediaStoreDataSource: MediaStoreAudioDataSource,
    private val appLocalDataSource: AppLocalAudioDataSource,
    private val artworkCacheDataSource: ArtworkCacheDataSource,
    private val pruneTracksUseCase: PruneTracksUseCase
) : AudioRepository {
    private val tracksFlow = MutableStateFlow<List<AudioTrack>>(emptyList())
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var artworkJob: Job? = null

    override fun observeTracks(source: AudioSource?): Flow<List<AudioTrack>> =
        tracksFlow.map { tracks ->
            if (source == null) tracks else tracks.filter { it.source == source }
        }

    override suspend fun refreshTracks(): Result<Unit> = runCatching {
        val publicTracks = mediaStoreDataSource.scanPublicMusic()
        val localTracks = appLocalDataSource.scanAppLocalMusic()
        val initialTracks = (publicTracks + localTracks)
            .distinctBy { it.uriString }
            .sortedBy { it.title.lowercase() }

        tracksFlow.value = initialTracks
        //Solo se ejecuta el pruneMissing... si el escaneo a devuelto pistas.
        pruneTracksUseCase(initialTracks.map { it.id })
        scheduleArtWorkEnrichment(initialTracks)
    }

    override suspend fun getTrackById(id: String): AudioTrack? {
        return tracksFlow.value.firstOrNull { it.id == id }
    }

    private fun scheduleArtWorkEnrichment(tracks: List<AudioTrack>) {
        artworkJob?.cancel()
        if (tracks.isEmpty()) return

        artworkJob = repoScope.launch {
            val semaphore = Semaphore(permits = 4)
            val updateById = mutableMapOf<String, String>()

            tracks.chunked(24).forEach { batch ->
                val resolvedBatch = coroutineScope {
                    batch.map { track ->
                        async {
                            semaphore.withPermit {
                                val resolved = artworkCacheDataSource.getOrExtractArtWork(
                                    trackId = track.id,
                                    uriString = track.uriString,
                                    isLocalFile = track.source == AudioSource.APP_LOCAL
                                )
                                track.id to resolved
                            }
                        }
                    }.awaitAll()
                }

                var changedInBatch = false
                for ([id, uri] in resolvedBatch) {
                    if (!uri.isNullOrBlank()) {
                        updateById[id] = uri
                        changedInBatch = true
                    }
                }

                if (changedInBatch) {
                    tracksFlow.value = tracksFlow.value.map { current ->
                        val cachedUri = updateById[current.id]
                        if (cachedUri != null && cachedUri != current.artWorkUriString) {
                            current.copy(artWorkUriString = cachedUri)
                        } else {
                            current
                        }
                    }
                }
            }
        }
    }
}