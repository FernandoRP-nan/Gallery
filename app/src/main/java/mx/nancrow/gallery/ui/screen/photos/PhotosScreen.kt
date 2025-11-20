package mx.nancrow.gallery.ui.screen.photos

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import mx.nancrow.gallery.ui.components.PhotoGridItem
import mx.nancrow.gallery.ui.components.SelectionBottomBar
import androidx.compose.foundation.lazy.grid.items
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PhotosScreen(
    viewModel: PhotosViewModel = hiltViewModel(),
    onPhotoClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp)
        ) {
            items(state.photos, key = { it.id }) { photo ->
                val selected = photo.id in state.selectedPhotoIds

                PhotoGridItem(
                    photo = photo,
                    selected = selected,
                    onClick = {
                        if (state.selectedPhotoIds.isNotEmpty()) {
                            viewModel.toggleSelection(photo.id)
                        } else {
                            onPhotoClick(photo.id)
                        }
                    },
                    onLongClick = {
                        viewModel.toggleSelection(photo.id)
                    }
                )
            }
        }

        if (state.selectedPhotoIds.isNotEmpty()) {
            SelectionBottomBar(
                selectedCount = state.selectedPhotoIds.size,
                onClearSelection = { viewModel.clearSelection() },
                onMoveToAlbum = { viewModel.moveSelectedToAlbum(/*albumId*/ 1L) },
                onDelete = { viewModel.deleteSelected() }
            )
        }
    }
}
