package es.bgaleralop.galeraaudio.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import es.bgaleralop.galeraaudio.ui.player.PlayerUiState
import es.bgaleralop.galeraaudio.ui.playlist.AddToPlaylistSheet

@Composable
fun GaleraPlaylistOverlays(
    uiState: PlayerUiState,
    snackbarHostState: SnackbarHostState,
    onDismissCreateDialog: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDeletePlaylist: (String) -> Unit,
    onDismissSheet: () -> Unit,
    onTogglePlaylist: (playlistId: String, currentlyMember: Boolean) -> Unit,
    onCreateAndAddTrack: (name: String, trackId: String) -> Unit,
    onConsumeFeedback: () -> Unit
) {
    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onConsumeFeedback()
    }

    if (uiState.showCreatePlaylistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismissCreateDialog,
            title = { Text("Nueva lista de reproducción") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = { onCreatePlaylist(name.trim()) }
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = onDismissCreateDialog) { Text("Cancelar") }
            }
        )
    }

    val pendingDelete = uiState.playlistPendingDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text("Eliminar «${pendingDelete.name}»") },
            text = {
                Text("Se eliminará la lista, pero los archivos de audio permanecerán en tu dispositivo.")
            },
            confirmButton = {
                TextButton(onClick = { onConfirmDeletePlaylist(pendingDelete.id) }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) { Text("Cancelar") }
            }
        )
    }

    val sheetTrack = uiState.trackForPlaylistSheet
    if (sheetTrack != null) {
        AddToPlaylistSheet(
            trackTitle = sheetTrack.title,
            playlists = uiState.playlists,
            memberPlaylistIds = uiState.memberPlaylistIdsForSheet,
            onTogglePlaylist = onTogglePlaylist,
            onCreateAndAdd = { newName -> onCreateAndAddTrack(newName, sheetTrack.id) },
            onDismiss = onDismissSheet
        )
    }
}