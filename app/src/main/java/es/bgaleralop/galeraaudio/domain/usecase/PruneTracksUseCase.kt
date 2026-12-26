package es.bgaleralop.galeraaudio.domain.usecase

import es.bgaleralop.galeraaudio.domain.repository.PlaylistRepository
import javax.inject.Inject

class PruneTracksUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    /**
     * Limpia referencias huérfanas en playlists tras un escaneo válido.
     * Si no hay permisos de lectura o la lista está vacía, no ejecuta la
     * limpieza para no borrar playlists por un fallo transitorio de MediaStore.
     */
    suspend operator fun invoke(
        validTrackIds: List<String>,
        hasAudioPermission: Boolean = true
    ): Result<Unit> = runCatching {
        if (!hasAudioPermission) return@runCatching
        val distinctIds = validTrackIds.distinct()
        if (distinctIds.isEmpty()) return@runCatching

        repository.pruneMissingTracks(distinctIds)
    }
}