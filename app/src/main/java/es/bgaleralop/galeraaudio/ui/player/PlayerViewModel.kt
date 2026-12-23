package es.bgaleralop.galeraaudio.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.domain.usecase.ObserveLastSessionUseCase
import es.bgaleralop.galeraaudio.domain.usecase.ObserveThemeUseCase
import es.bgaleralop.galeraaudio.domain.usecase.ObserveTracksUseCase
import es.bgaleralop.galeraaudio.domain.usecase.RefreshTracksUseCase
import es.bgaleralop.galeraaudio.domain.usecase.SetThemeModeUseCase
import es.bgaleralop.galeraaudio.playback.PlaybackController
import es.bgaleralop.galeraaudio.playback.PlaybackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val observeTracks: ObserveTracksUseCase,
    private val refreshTracks: RefreshTracksUseCase,
    private val observeLastSession: ObserveLastSessionUseCase,
    private val observeThemeMode: ObserveThemeUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val playbackController: PlaybackController
) : ViewModel() {
    private val selectedSource = MutableStateFlow<AudioSource?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val isPlayerExpanded = MutableStateFlow(false)
    private var sessionRestored = false

    val uiState: StateFlow<PlayerUiState> = combine(
        observeTracks(null),
        selectedSource,
        isRefreshing,
        errorMessage,
        observeThemeMode(),
        observeLastSession(),
        isPlayerExpanded,
        playbackController.state
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allTracks = values[0] as List<AudioTrack>
        val sourceFilter = values[1] as AudioSource?
        val refreshing = values[2] as Boolean
        val error = values[3] as String?
        val theme = values[4] as ThemeMode
        val session = values[5] as PlaybackSession
        val expanded = values[6] as Boolean
        val playback = values[7] as PlaybackState

        val filtered =
            if (sourceFilter == null) allTracks else allTracks.filter { it.source == sourceFilter }

        if (!sessionRestored && playback.isConnected && allTracks.isNotEmpty() && session.trackId != null) {
            sessionRestored = true
            playbackController.prepareSession(tracks = allTracks, session = session)
        }

        PlayerUiState(
            tracks = filtered,
            selectedSource = sourceFilter,
            isRefreshing = refreshing,
            errorMessage = error,
            themeMode = theme,
            lastSession = session,
            isPlayerExpanded = expanded,
            playback = playback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlayerUiState()
    )

    init {
        playbackController.connect()
        refreshLibrary()
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            refreshTracks()
                .onFailure {
                    errorMessage.value = it.message ?: "Error al escanear las fuentes de datos"
                }
            isRefreshing.value = false
        }
    }

    fun selectSourceFilter(source: AudioSource?) {
        selectedSource.value = source
    }

    fun onTrackSelected(track: AudioTrack) {
        val currentList = uiState.value.tracks.ifEmpty { return }
        val index = currentList.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playbackController.setQueueAndPlay(
            tracks = currentList,
            startIndex = index,
            startPositionMs = 0L,
            autoPlay = true
        )

        isPlayerExpanded.value = true
    }

    fun expandPlayer() {
        isPlayerExpanded.value = true
    }

    fun minimizePlayer() {
        isPlayerExpanded.value = false
    }

    fun togglePlayPause() = playbackController.togglePlayPause()
    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)
    fun skipForward30s() = playbackController.skipForward30s()
    fun skipBackward30s() = playbackController.skipBackward30s()
    fun skipNext() = playbackController.skipNext()
    fun skipPrevious() = playbackController.skipPrevious()

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            setThemeMode(mode)
        }
    }

    override fun onCleared() {
        playbackController.release()
        super.onCleared()
    }
}