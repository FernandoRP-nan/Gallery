package mx.nancrow.gallery.ui.screen.collections

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import mx.nancrow.gallery.ui.components.AlbumRow
import mx.nancrow.gallery.ui.components.PhotoThumbnail
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CollectionsScreen(
    viewModel: CollectionsViewModel = hiltViewModel(),
    onPhotoClick: (Long) -> Unit,
    onAlbumClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()


    // 👇 Esto hace que se recargue cada vez que entras a la pantalla
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    LazyColumn {

        // 🔹 1. Sección ANCLADO
        item {
            Text(
                text = "Anclado",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (state.pinnedPhotos.isEmpty()) {
            item {
                Text(
                    text = "No hay fotos ancladas",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            item {
                LazyRow {
                    items(state.pinnedPhotos) { photo ->
                        PhotoThumbnail(
                            photo = photo,
                            onClick = { onPhotoClick(photo.id) }
                        )
                    }
                }
            }
        }

        // 🔹 2. Sección ÁLBUMES
        item {
            Text(
                text = "Álbumes",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (state.albums.isEmpty()) {
            item {
                Text(
                    text = "No se encontraron álbumes",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            items(state.albums) { album ->
                AlbumRow(
                    album = album,
                    onClick = { onAlbumClick(album.id) }
                )
            }
        }

        // 🔹 3. Sección ELIMINADO RECIENTEMENTE
        item {
            Text(
                text = "Eliminado recientemente",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (state.recentlyDeleted.isEmpty()) {
            item {
                Text(
                    text = "No hay fotos eliminadas recientemente",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            item {
                LazyRow {
                    items(state.recentlyDeleted) { photo ->
                        PhotoThumbnail(
                            photo = photo,
                            onClick = { onPhotoClick(photo.id) }
                        )
                    }
                }
            }
        }
    }
}
