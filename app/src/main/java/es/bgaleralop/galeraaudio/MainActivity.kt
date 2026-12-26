package es.bgaleralop.galeraaudio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.ui.components.FullPlayerSheet
import es.bgaleralop.galeraaudio.ui.components.GaleraPlaylistOverlays
import es.bgaleralop.galeraaudio.ui.components.MiniPlayer
import es.bgaleralop.galeraaudio.ui.components.TrackListScreen
import es.bgaleralop.galeraaudio.ui.player.PlayerViewModel
import es.bgaleralop.galeraaudio.ui.theme.GaleraAudioTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: PlayerViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.refreshLibrary(hasPermission = hasAudioPermission())
            }

            LaunchedEffect(Unit) {
                val needed = buildList {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.READ_MEDIA_AUDIO
                            )
                            != PackageManager.PERMISSION_GRANTED
                        ) add(Manifest.permission.READ_MEDIA_AUDIO)

                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                            != PackageManager.PERMISSION_GRANTED
                        ) add(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            )
                            != PackageManager.PERMISSION_GRANTED
                        ) add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }
                if (needed.isNotEmpty()) {
                    permissionLauncher.launch(needed.toTypedArray())
                } else {
                    viewModel.refreshLibrary(hasPermission = true)
                }
            }
            GaleraAudioTheme(themeMode = uiState.themeMode) {
                val nextTheme = when (uiState.themeMode) {
                    ThemeMode.SYSTEM -> ThemeMode.LIGHT
                    ThemeMode.LIGHT -> ThemeMode.DARK
                    ThemeMode.DARK -> ThemeMode.SYSTEM
                }

                Box(modifier = Modifier.fillMaxSize()) {

                    TrackListScreen(
                        tracks = uiState.tracks,
                        selectedSource = uiState.selectedSource,
                        currentTrackId = uiState.playback.currentTrack?.id,
                        isRefreshing = uiState.isRefreshing,
                        themeMode = uiState.themeMode,
                        errorMessage = uiState.errorMessage,
                        playlists = uiState.playlists,
                        selectedPlaylistId = uiState.selectedPlaylistId,
                        onSelectPlaylist = viewModel::selectPlaylistFilter,
                        onSelectSource = viewModel::selectSourceFilter,
                        onCreatePlaylistClick = viewModel::openCreatePlaylistDialog,
                        onDeletePlaylistClick = viewModel::requestDeletePlaylist,
                        onAddToPlaylistClick = viewModel::openPlaylistSheet,
                        onRemoveFromPlaylistClick = { track ->
                            viewModel.removeTrackFromActivePlaylist(track.id)
                        },
                        onRefresh = {
                            viewModel.refreshLibrary(hasPermission = hasAudioPermission())
                        },
                        onCycleTheme = { viewModel.updateThemeMode(nextTheme) },
                        onTrackClick = viewModel::onTrackSelected,
                        bottomBar = {
                            MiniPlayer(
                                playback = uiState.playback,
                                onExpand = viewModel::expandPlayer,
                                onTogglePlayPause = viewModel::togglePlayPause
                            )
                        },
                    )

                    if (uiState.isPlayerExpanded && uiState.playback.currentTrack != null) {
                        FullPlayerSheet(
                            playback = uiState.playback,
                            onDismiss = viewModel::minimizePlayer,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSeekTo = viewModel::seekTo,
                            onSkipForward = viewModel::skipForward30s,
                            onSkipBackward = viewModel::skipBackward30s,
                            onSkipNext = viewModel::skipNext,
                            onSkipPrevious = viewModel::skipPrevious,
                            onAddToPlaylistClick = viewModel::openPlaylistSheet
                        )
                    }

                    GaleraPlaylistOverlays(
                        uiState = uiState,
                        snackbarHostState = snackbarHostState,
                        onDismissCreateDialog = viewModel::dismissCreatePlaylistDialog,
                        onCreatePlaylist = viewModel::createPlaylist,
                        onDismissDeleteDialog = viewModel::dismissDeletePlaylistDialog,
                        onConfirmDeletePlaylist = viewModel::confirmDeletePlaylist,
                        onDismissSheet = viewModel::dismissPlaylistSheet,
                        onTogglePlaylist = { playlistId, currentlyMember ->
                            val trackId =
                                uiState.trackForPlaylistSheet?.id ?: return@GaleraPlaylistOverlays
                            viewModel.toggleTrackInPlaylist(playlistId, trackId, currentlyMember)
                        },
                        onCreateAndAddTrack = viewModel::createPlaylistAndTrack,
                        onConsumeFeedback = viewModel::consumeFeedback
                    )

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 72.dp)
                    )
                }
            }
        }
    }
}
