package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso encargado de obtener la ultima sessión de las preferencias de la app.
 */
class ObserveLastSessionUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    operator fun invoke(): Flow<PlaybackSession> = repository.observeLastSession()
}

