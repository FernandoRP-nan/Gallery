// mx/nancrow/gallery/ui/screen/collections/CollectionsScreen.kt
package mx.nancrow.gallery.ui.screen.collections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import mx.nancrow.gallery.ui.components.AlbumRow
import mx.nancrow.gallery.ui.components.PhotoThumbnail

@Composable
fun CollectionsScreen(
    viewModel: CollectionsViewModel = hiltViewModel(),
    onPhotoClick: (Long) -> Unit,
    onAlbumClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newAlbumName by remember { mutableStateOf("") }

    // ---------- DIÁLOGO CREAR ÁLBUM ----------
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                newAlbumName = ""
            },
            title = { Text("Nuevo álbum") },
            text = {
                OutlinedTextField(
                    value = newAlbumName,
                    onValueChange = { newAlbumName = it },
                    label = { Text("Nombre del álbum") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newAlbumName.trim()
                        if (name.isNotEmpty()) {
                            viewModel.createAlbum(name)
                            showCreateDialog = false
                            newAlbumName = ""
                        }
                    }
                ) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        newAlbumName = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // ---------- CONTENIDO PRINCIPAL ----------
    LazyColumn {
        // Sección Anclado
        if (state.pinnedPhotos.isNotEmpty()) {
            item {
                Text(
                    "Anclado",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            item {
                LazyRow {
                    items(state.pinnedPhotos) { photo ->
                        PhotoThumbnail(photo, onClick = { onPhotoClick(photo.id) })
                    }
                }
            }
        }

        // Sección Álbumes
        item {
            Row(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Álbumes",
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Nuevo álbum"
                    )
                }
            }
        }
        items(state.albums) { album ->
            AlbumRow(
                album = album,
                onClick = { onAlbumClick(album.id) }
            )
        }

        // Sección Eliminado recientemente
        if (state.recentlyDeleted.isNotEmpty()) {
            item {
                Text(
                    "Eliminado recientemente",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            item {
                LazyRow {
                    items(state.recentlyDeleted) { photo ->
                        PhotoThumbnail(photo, onClick = { onPhotoClick(photo.id) })
                    }
                }
            }
        }
    }
}
