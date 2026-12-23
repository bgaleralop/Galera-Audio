package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso encargado de manejar el listado de canciones.
 */
class ObserveTracksUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    operator fun invoke(source: AudioSource? = null): Flow<List<AudioTrack>> =
        repository.observeTracks(source)
}

