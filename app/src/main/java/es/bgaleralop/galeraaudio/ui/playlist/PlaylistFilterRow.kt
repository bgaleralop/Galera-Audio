package es.bgaleralop.galeraaudio.ui.playlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.bgaleralop.galeraaudio.domain.model.Playlist

@Composable
fun PlaylistFilterRow(
    playlists: List<Playlist>,
    selectedPlaylistId: String?,
    onSelectedPlaylist: (String?) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onDeletePlaylistClick: (Playlist) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        item {
            FilterChip(
                selected = selectedPlaylistId == null,
                onClick = { onSelectedPlaylist(null) },
                label = { Text("Todas") }
            )
        }
        items(items = playlists, key = { it.id }) { playlist ->
            FilterChip(
                selected = selectedPlaylistId == playlist.id,
                onClick = {
                    onSelectedPlaylist(
                        if (selectedPlaylistId == playlist.id) null else playlist.id
                    )
                },
                label = { Text("${playlist.name} (${playlist.trackCount})") }
            )
        }
        item {
            AssistChip(
                onClick = onCreatePlaylistClick,
                label = { Text("Nueva lista") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }

    val activePlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }
    if (activePlaylist != null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = "${activePlaylist.name} · ${activePlaylist.trackCount} pistas.",
                style = MaterialTheme.typography.labelLarge
            )
            TextButton(onClick = { onDeletePlaylistClick(activePlaylist) }) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Eliminar Pista")
            }
        }
    }
}