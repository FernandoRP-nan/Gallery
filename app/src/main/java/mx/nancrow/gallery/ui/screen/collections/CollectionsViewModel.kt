// mx/nancrow/gallery/ui/screen/collections/CollectionsViewModel.kt
package mx.nancrow.gallery.ui.screen.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.repository.GalleryRepository
import javax.inject.Inject

data class CollectionsUiState(
    val pinnedPhotos: List<Photo> = emptyList(),
    val albums: List<Album> = emptyList(),
    val recentlyDeleted: List<Photo> = emptyList()
)

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionsUiState())
    val uiState: StateFlow<CollectionsUiState> = _uiState

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val photos = repository.getAllPhotos()
            val albums = repository.getAlbums()

            _uiState.value = CollectionsUiState(
                pinnedPhotos = photos.filter { it.isPinned && !it.isDeleted },
                // aquí van tanto buckets del sistema como álbumes custom
                albums = albums,
                recentlyDeleted = photos.filter { it.isDeleted }
            )
        }
    }

    fun createAlbum(name: String) {
        viewModelScope.launch {
            // por ahora álbum raíz (sin parentId)
            repository.createCustomAlbum(name = name, parentId = null)
            // recargamos datos para que aparezca en la UI
            loadData()
        }
    }

    fun onAlbumClick(albumId: Long) {
        // la navegación la manejas desde el Composable (ya lo haces con onAlbumClick)
    }
}
