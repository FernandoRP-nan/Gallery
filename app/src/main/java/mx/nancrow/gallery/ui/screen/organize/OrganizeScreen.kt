package mx.nancrow.gallery.ui.screen.organize

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.nancrow.gallery.ui.components.PhotoGridItem
import mx.nancrow.gallery.ui.components.SelectionBottomBar
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.grid.items
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun OrganizeScreen(
    viewModel: OrganizeViewModel = hiltViewModel(),
    onPhotoClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn {
        state.sections.forEach { section ->
            item {
                Text(
                    text = section.title,  // "Recientes", "Octubre 2025", etc.
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(8.dp)
                )
            }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    items(section.photos, key = { it.id }) { photo ->
                        PhotoGridItem(
                            photo = photo,
                            selected = photo.id in state.selectedPhotoIds,
                            onClick = { onPhotoClick(photo.id) },
                            onLongClick = { viewModel.toggleSelection(photo.id) }
                        )
                    }
                }
            }
        }
    }

    if (state.selectedPhotoIds.isNotEmpty()) {
        SelectionBottomBar(
            selectedCount = state.selectedPhotoIds.size,
            onClearSelection = { viewModel.clearSelection() },
            onMoveToAlbum = { /* mover a álbumes concretos */ },
            onDelete = { viewModel.deleteSelected() }
        )
    }
}
