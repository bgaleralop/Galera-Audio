package es.bgaleralop.galeraaudio.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.model.Playlist
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.domain.repository.PlaylistRepository
import es.bgaleralop.galeraaudio.domain.usecase.ObserveLastSessionUseCase
import es.bgaleralop.galeraaudio.domain.usecase.ObserveThemeUseCase
import es.bgaleralop.galeraaudio.domain.usecase.ObserveTracksUseCase
import es.bgaleralop.galeraaudio.domain.usecase.PruneTracksUseCase
import es.bgaleralop.galeraaudio.domain.usecase.RefreshTracksUseCase
import es.bgaleralop.galeraaudio.domain.usecase.SetThemeModeUseCase
import es.bgaleralop.galeraaudio.playback.PlaybackController
import es.bgaleralop.galeraaudio.playback.PlaybackState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val observeTracks: ObserveTracksUseCase,
    private val refreshTracks: RefreshTracksUseCase,
    private val pruneTracks: PruneTracksUseCase,
    private val observeLastSession: ObserveLastSessionUseCase,
    private val observeThemeMode: ObserveThemeUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val playlistRepository: PlaylistRepository,
    private val playbackController: PlaybackController
) : ViewModel() {
    private val selectedSource = MutableStateFlow<AudioSource?>(null)
    private val selectedPlaylistId = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val feedbackMessage = MutableStateFlow<String?>(null)
    private val isPlayerExpanded = MutableStateFlow(false)
    private val showCreatePlaylistDialog = MutableStateFlow(false)
    private val playlistPendingDelete = MutableStateFlow<Playlist?>(null)
    private val trackForPlaylistSheet = MutableStateFlow<AudioTrack?>(null)
    private var sessionRestored = false

    private val activePlaylistTrackIdsFlow = selectedPlaylistId.flatMapLatest { playlistId ->
        if (playlistId == null) {
            flowOf(emptyList())
        } else {
            playlistRepository.observeTrackIdsForPlaylist(playlistId)
        }
    }

    private val memberPlaylistIdsForSheetFlow = trackForPlaylistSheet.flatMapLatest { track ->
        if (track == null) {
            flowOf(emptySet())
        } else {
            playlistRepository.observePlaylistIdsForTrack(track.id).map { it.toSet() }
        }
    }

    private val basePlayerFlow = combine(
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
        BasePlayerData(
            allTracks = values[0] as List<AudioTrack>,
            sourceFilter = values[1] as? AudioSource,
            refreshing = values[2] as Boolean,
            error = values[3] as String?,
            theme = values[4] as ThemeMode,
            session = values[5] as PlaybackSession,
            expanded = values[6] as Boolean,
            playback = values[7] as PlaybackState
        )
    }

    private val playlistMetaFlow = combine(
        selectedPlaylistId,
        showCreatePlaylistDialog,
        playlistPendingDelete,
        trackForPlaylistSheet,
        feedbackMessage
    ) { playlistId, showCreate, pendingDelete, sheetTrack, feedback ->
        PlaylistMetaData(
            selectedPlaylistId = playlistId,
            showCreateDialog = showCreate,
            pendingDelete = pendingDelete,
            sheetTrack = sheetTrack,
            feedback = feedback
        )
    }

    private val playlistDataFlow = combine(
        playlistRepository.observePlaylists(),
        activePlaylistTrackIdsFlow,
        memberPlaylistIdsForSheetFlow,
        playlistMetaFlow
    ) { playlists, activeTrackIds, sheetMembers, meta ->
        PlaylistCombinedData(
            playlists = playlists,
            activeTrackIds = activeTrackIds,
            sheetMembers = sheetMembers,
            meta = meta
        )
    }


    val uiState: StateFlow<PlayerUiState> = combine(
        basePlayerFlow,
        playlistDataFlow
    ) { base, pl ->
        val orderedTracks = if (pl.meta.selectedPlaylistId == null) {
            base.allTracks
        } else {
            val byId = base.allTracks.associateBy { it.id }
            val indexById = pl.activeTrackIds.withIndex().associate { it.value to it.index }

            base.allTracks
                .filter { it.id in indexById }
                .sortedBy { indexById[it.id] ?: Int.MAX_VALUE }
                .mapNotNull { byId[it.id] }
        }

        val filteredTracks = if (base.sourceFilter == null) {
            orderedTracks
        } else {
            orderedTracks.filter { it.source == base.sourceFilter }
        }

        if (
            !sessionRestored &&
            base.playback.isConnected &&
            base.allTracks.isNotEmpty() &&
            base.session.trackId != null
        ) {
            sessionRestored = true
            playbackController.prepareSession(
                tracks = base.allTracks,
                session = base.session,
            )
        }

        PlayerUiState(
            tracks = filteredTracks,
            selectedSource = base.sourceFilter,
            isRefreshing = base.refreshing,
            errorMessage = base.error,
            themeMode = base.theme,
            lastSession = base.session,
            isPlayerExpanded = base.expanded,
            playback = base.playback,
            playlists = pl.playlists,
            selectedPlaylistId = pl.meta.selectedPlaylistId,
            activePlaylistTrackIds = pl.activeTrackIds,
            showCreatePlaylistDialog = pl.meta.showCreateDialog,
            playlistPendingDelete = pl.meta.pendingDelete,
            trackForPlaylistSheet = pl.meta.sheetTrack,
            memberPlaylistIdsForSheet = pl.sheetMembers,
            feedbackMessage = pl.meta.feedback,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlayerUiState()
    )

    init {
        playbackController.connect()
        refreshLibrary(hasPermission = true)
    }

    fun refreshLibrary(hasPermission: Boolean) {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            val currentIds = uiState.value.tracks.map { it.id }
            refreshTracks()
                .onSuccess {
                    if (hasPermission && currentIds.isNotEmpty()) {
                        pruneTracks(validTrackIds = currentIds, hasAudioPermission = true)
                    }
                }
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


    fun selectPlaylistFilter(playlistId: String?) {
        selectedPlaylistId.value = if (selectedPlaylistId.value == playlistId) null else playlistId
    }

    fun openCreatePlaylistDialog() {
        showCreatePlaylistDialog.value = true
    }

    fun dismissCreatePlaylistDialog() {
        showCreatePlaylistDialog.value = false
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name)
                .onSuccess { created ->
                    showCreatePlaylistDialog.value = false
                    selectedPlaylistId.value = created.id
                    feedbackMessage.value = "Lista <<${created.name}>> creada."
                }
                .onFailure {
                    feedbackMessage.value = it.message ?: "No se pudo crear la lista."
                }
        }
    }

    fun requestDeletePlaylist(playlist: Playlist) {
        playlistPendingDelete.value = playlist
    }

    fun dismissDeletePlaylistDialog() {
        playlistPendingDelete.value = null
    }

    fun confirmDeletePlaylist(playlistId: String) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
                .onSuccess {
                    if (selectedPlaylistId.value == playlistId) {
                        selectedPlaylistId.value = null
                    }
                    playlistPendingDelete.value = null
                    feedbackMessage.value = "Lista eliminada."
                }
                .onFailure {
                    feedbackMessage.value = it.message ?: "No se pudo eliminar la lista."
                }
        }
    }

    fun openPlaylistSheet(track: AudioTrack) {
        trackForPlaylistSheet.value = track
    }

    fun dismissPlaylistSheet() {
        trackForPlaylistSheet.value = null
    }

    fun toggleTrackInPlaylist(playlistId: String, trackId: String, currentlyMember: Boolean) {
        viewModelScope.launch {
            val result = if (currentlyMember) {
                playlistRepository.removeTrackFromPlaylist(
                    playlistId = playlistId,
                    trackId = trackId
                )
            } else {
                playlistRepository.addTrackToPlaylist(playlistId, trackId)
            }
            result.onFailure {
                feedbackMessage.value = it.message ?: "No se pudo actualizar la lista."
            }
        }
    }

    fun createPlaylistAndTrack(name: String, trackId: String) {
        viewModelScope.launch {
            playlistRepository.createPlaylistAndAddTrack(name, trackId)
                .onSuccess { created ->
                    feedbackMessage.value = "Añadida a <<${created.name}>>"
                }
                .onFailure {
                    feedbackMessage.value = it.message ?: "No se pudo crear la lista"
                }
        }
    }

    fun removeTrackFromActivePlaylist(trackId: String) {
        val activeId = selectedPlaylistId.value ?: return
        viewModelScope.launch {
            playlistRepository.removeTrackFromPlaylist(activeId, trackId)
                .onSuccess {
                    feedbackMessage.value = "Eliminada de la lista."
                }
        }
    }

    fun consumeFeedback() {
        feedbackMessage.value = null
    }

    // Clases de datos internas para facilitar el manejo de la información del viewmodel
    private data class BasePlayerData(
        val allTracks: List<AudioTrack>,
        val sourceFilter: AudioSource?,
        val refreshing: Boolean,
        val error: String?,
        val theme: ThemeMode,
        val session: PlaybackSession,
        val expanded: Boolean,
        val playback: PlaybackState
    )

    private data class PlaylistMetaData(
        val selectedPlaylistId: String?,
        val showCreateDialog: Boolean,
        val pendingDelete: Playlist?,
        val sheetTrack: AudioTrack?,
        val feedback: String?
    )

    private data class PlaylistCombinedData(
        val playlists: List<Playlist>,
        val activeTrackIds: List<String>,
        val sheetMembers: Set<String>,
        val meta: PlaylistMetaData
    )
}