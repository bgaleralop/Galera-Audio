package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.domain.repository.PreferencesRepository
import javax.inject.Inject

/**
 * Caso de uso encargado de guardar el tema en las preferencias de la app.
 */
class SetThemeModeUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    suspend operator fun invoke(theme: ThemeMode) = repository.setThemeMode(theme)
}