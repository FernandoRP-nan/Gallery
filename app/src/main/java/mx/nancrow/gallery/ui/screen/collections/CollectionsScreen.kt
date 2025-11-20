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
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CollectionsScreen(
    viewModel: CollectionsViewModel = hiltViewModel(),
    onPhotoClick: (Long) -> Unit,
    onAlbumClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn {
        // Sección Anclado
        if (state.pinnedPhotos.isNotEmpty()) {
            item { Text("Anclado", style = MaterialTheme.typography.titleMedium) }
            item {
                LazyRow {
                    items(state.pinnedPhotos) { photo ->
                        PhotoThumbnail(photo, onClick = { onPhotoClick(photo.id) })
                    }
                }
            }
        }

        // Sección Álbumes
        item { Text("Álbumes", style = MaterialTheme.typography.titleMedium) }
        items(state.albums) { album ->
            AlbumRow(
                album = album,
                onClick = { onAlbumClick(album.id) }
            )
        }

        // Sección Eliminado recientemente
        if (state.recentlyDeleted.isNotEmpty()) {
            item { Text("Eliminado recientemente", style = MaterialTheme.typography.titleMedium) }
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
