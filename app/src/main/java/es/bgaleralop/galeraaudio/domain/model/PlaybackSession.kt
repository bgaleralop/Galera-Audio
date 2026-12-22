package es.bgaleralop.galeraaudio.domain.model

/**
 * Represent a playback session
 */
data class PlaybackSession(
    val trackId: String? = null,
    val uriString: String? = null,
    val positionMs: Long = 0L
)