package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.repository.AudioRepository
import javax.inject.Inject

/**
 * Caso de uso encargado de refrescar el listado de canciones.
 */
class RefreshTracksUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshTracks()
}