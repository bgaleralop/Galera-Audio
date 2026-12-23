package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.repository.PreferencesRepository
import javax.inject.Inject

/**
 * Caso de uso encargado de guardar la session actual en el repositorio.
 */
class SavePlaybackSessionUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    suspend operator fun invoke(session: PlaybackSession) {
        val sanitizedPosition = session.positionMs.coerceAtLeast(0L)
        repository.saveLastSession(
            session.copy(positionMs = sanitizedPosition)
        )
    }
}