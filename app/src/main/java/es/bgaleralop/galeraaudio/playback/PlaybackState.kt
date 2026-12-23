package es.bgaleralop.galeraaudio.playback

import es.bgaleralop.galeraaudio.domain.model.AudioTrack

/**
 * Clase de datos para almacenar el estado de la reproducción.
 */
data class PlaybackState(
    val isConnected: Boolean = false,
    val isPlaying: Boolean = false,
    val currentTrack: AudioTrack? = null,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)
