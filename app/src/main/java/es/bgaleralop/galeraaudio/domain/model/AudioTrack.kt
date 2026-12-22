package es.bgaleralop.galeraaudio.domain.model

/**
 * Represent a audioTrack file that can be played
 */
data class AudioTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val uriString: String,
    val source: AudioSource,
    val artWorkUriString: String? = null
)