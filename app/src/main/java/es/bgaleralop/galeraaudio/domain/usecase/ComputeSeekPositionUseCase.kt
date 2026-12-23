package es.bgaleralop.galeraaudio.domain.usecase

import javax.inject.Inject

/**
 * Obtiene la posición de la canción en ms.
 */
class ComputeSeekPositionUseCase @Inject constructor() {
    operator fun invoke(
        currentPositionMs: Long,
        deltaMs: Long,
        durationMs: Long
    ): Long {
        if (durationMs <= 0L) return 0L
        return (currentPositionMs + deltaMs).coerceIn(0L, durationMs)
    }

    companion object {
        const val SKIP_INTERVAL_MS = 30_000L //Valor para el salto de la canción en ms
    }
}