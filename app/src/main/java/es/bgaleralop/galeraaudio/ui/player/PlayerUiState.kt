package es.bgaleralop.galeraaudio.ui.player


import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.playback.PlaybackState

data class PlayerUiState(
    val tracks: List<AudioTrack> = emptyList(),
    val selectedSource: AudioSource? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lastSession: PlaybackSession = PlaybackSession(),
    val isPlayerExpanded: Boolean = false,
    val playback: PlaybackState = PlaybackState()
)
