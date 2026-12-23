package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso encargado de obtener el tema actual desde las preferencias de la app.
 */
class ObserveThemeUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    operator fun invoke(): Flow<ThemeMode> = repository.observeThemeMode()
}

