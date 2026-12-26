package es.bgaleralop.galeraaudio.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PlaylistAddCircle
import androidx.compose.material.icons.outlined.PlaylistRemove
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.model.Playlist
import es.bgaleralop.galeraaudio.domain.model.ThemeMode
import es.bgaleralop.galeraaudio.ui.playlist.ActivePlaylistBanner
import es.bgaleralop.galeraaudio.ui.playlist.PlaylistFilterRow
import es.bgaleralop.galeraaudio.ui.theme.GaleraAudioTheme
import es.bgaleralop.galeraaudio.ui.util.formatDuration

@Composable
fun TrackListScreen(
    tracks: List<AudioTrack>,
    selectedSource: AudioSource?,
    currentTrackId: String?,
    isRefreshing: Boolean,
    themeMode: ThemeMode,
    errorMessage: String?,
    playlists: List<Playlist>,
    selectedPlaylistId: String?,
    onSelectSource: (AudioSource?) -> Unit,
    onSelectPlaylist: (String?) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onDeletePlaylistClick: (Playlist) -> Unit,
    onAddToPlaylistClick: (AudioTrack) -> Unit,
    onRemoveFromPlaylistClick: (AudioTrack) -> Unit,
    onRefresh: () -> Unit,
    onCycleTheme: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    bottomBar: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeIcon = when (themeMode) {
        ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
        ThemeMode.LIGHT -> Icons.Outlined.LightMode
        ThemeMode.DARK -> Icons.Outlined.DarkMode
    }

    val activePlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Galera Audio Player") },
                actions = {
                    IconButton(onClick = onCycleTheme) {
                        Icon(imageVector = themeIcon, contentDescription = "Cambiar Tema")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar biblioteca"
                        )
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSource == null,
                    onClick = { onSelectSource(null) },
                    label = { Text("Todas") }
                )
                FilterChip(
                    selected = selectedSource == AudioSource.PUBLIC_MUSIC,
                    onClick = { onSelectSource(AudioSource.PUBLIC_MUSIC) },
                    label = { Text("Music") }
                )
                FilterChip(
                    selected = selectedSource == AudioSource.APP_LOCAL,
                    onClick = { onSelectSource(AudioSource.APP_LOCAL) },
                    label = { Text("Local") }
                )
            }

            PlaylistFilterRow(
                playlists = playlists,
                selectedPlaylistId = selectedPlaylistId,
                onSelectedPlaylist = onSelectPlaylist,
                onCreatePlaylistClick = onCreatePlaylistClick,
                onDeletePlaylistClick = onDeletePlaylistClick,
            )

            if (activePlaylist != null) {
                ActivePlaylistBanner(
                    playlist = activePlaylist,
                    visibleCount = tracks.size,
                    onDeleteClick = { onDeletePlaylistClick(activePlaylist) }
                )
            }

            if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (tracks.isEmpty() && !isRefreshing) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (activePlaylist != null) {
                            "No hay pistas en esta lista para el origen seleccionado."
                        } else {
                            "No se encontraron pistas en este origen."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(tracks, key = { it.id }) { track ->
                        TrackRow(
                            track = track,
                            isCurrent = track.id == currentTrackId,
                            showRemoveFromPlaylist = activePlaylist != null,
                            onClick = { onTrackClick(track) },
                            onAddToPlaylistClick = { onAddToPlaylistClick(track) },
                            onRemoveFromPlaylistClick = { onRemoveFromPlaylistClick(track) }
                        )
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackRow(
    track: AudioTrack,
    isCurrent: Boolean,
    showRemoveFromPlaylist: Boolean,
    onClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onRemoveFromPlaylistClick: () -> Unit
) {
    Surface(
        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArtworkThumbnail(
                artworkUriString = track.artWorkUriString,
                size = 48.dp,
                shape = RoundedCornerShape(8.dp),
                iconSize = 24.dp
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sourceLabel = if (track.source == AudioSource.PUBLIC_MUSIC) "Music" else "Local"
                Text(
                    text = "${track.artist} · $sourceLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatDuration(track.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showRemoveFromPlaylist) {
                IconButton(onClick = onRemoveFromPlaylistClick) {
                    Icon(
                        imageVector = Icons.Outlined.PlaylistRemove,
                        contentDescription = null
                    )
                }
            }
            IconButton(onClick = onAddToPlaylistClick) {
                Icon(
                    imageVector = Icons.Outlined.PlaylistAddCircle,
                    contentDescription = null
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TrackListScreenPreview() {
    GaleraAudioTheme() {
        TrackListScreen(
            tracks = listOf(
                AudioTrack(
                    "1",
                    "prueba",
                    "desconocido",
                    180 * 1000L,
                    "añlksdjfÇ",
                    AudioSource.PUBLIC_MUSIC
                ),
                AudioTrack(
                    "2",
                    "prueba2",
                    "desconocido",
                    150 * 1000L,
                    "añlksdjfÇ",
                    AudioSource.PUBLIC_MUSIC
                ),
                AudioTrack(
                    "3",
                    "prueba3",
                    "desconocido",
                    120 * 1000L,
                    "añlksdjfÇ",
                    AudioSource.PUBLIC_MUSIC
                )
            ),
            selectedSource = AudioSource.PUBLIC_MUSIC,
            currentTrackId = "1",
            isRefreshing = false,
            themeMode = ThemeMode.DARK,
            errorMessage = null,
            onSelectSource = {},
            onRefresh = {},
            onCycleTheme = {},
            onTrackClick = {},
            bottomBar = {},
            playlists = emptyList(),
            selectedPlaylistId = "",
            onSelectPlaylist = {},
            onCreatePlaylistClick = {},
            onDeletePlaylistClick = {},
            onAddToPlaylistClick = {},
            onRemoveFromPlaylistClick = {},
        )
    }
}