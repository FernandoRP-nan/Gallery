// app/src/main/java/mx/nancrow/gallery/ui/screen/photos/PhotosScreen.kt
package mx.nancrow.gallery.ui.screen.photos

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.ui.components.PhotoGridItem

@Composable
fun PhotosScreen(
    viewModel: PhotosViewModel = hiltViewModel(),
    onPhotoClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val pagingItems: LazyPagingItems<Photo> = viewModel.pagedPhotos.collectAsLazyPagingItems()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // -------- GRID DE FOTOS (PAGING) --------
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp)
        ) {
            items(
                count = pagingItems.itemCount,
                key = { index ->
                    pagingItems[index]?.id ?: index.toLong()
                }
            ) { index ->
                val photo = pagingItems[index] ?: return@items
                val selected = photo.id in uiState.selectedPhotoIds

                PhotoGridItem(
                    photo = photo,
                    selected = selected,
                    onClick = {
                        if (uiState.selectedPhotoIds.isNotEmpty()) {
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

        // -------- LOADING INICIAL --------
        if (pagingItems.loadState.refresh is androidx.paging.LoadState.Loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // -------- ERROR INICIAL --------
        val errorState = pagingItems.loadState.refresh as? androidx.paging.LoadState.Error
        if (errorState != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Error al cargar fotos: ${errorState.error.message}")
            }
        }

        // -------- ESTADO VACÍO (sin fotos) --------
        val isNotLoading = pagingItems.loadState.refresh !is androidx.paging.LoadState.Loading
        if (pagingItems.itemCount == 0 && errorState == null && isNotLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay fotos disponibles")
            }
        }
    }
}
