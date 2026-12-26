package es.bgaleralop.galeraaudio.ui.player


import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.model.Playlist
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
    val playback: PlaybackState = PlaybackState(),
    // v1.2.0 - Playlists
    val playlists: List<Playlist> = emptyList(),
    val selectedPlaylistId: String? = null,
    val activePlaylistTrackIds: List<String> = emptyList(),
    val showCreatePlaylistDialog: Boolean = false,
    val playlistPendingDelete: Playlist? = null,
    val trackForPlaylistSheet: AudioTrack? = null,
    val memberPlaylistIdsForSheet: Set<String> = emptySet(),
    val feedbackMessage: String? = null
)
