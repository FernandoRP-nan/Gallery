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
                albums = albums.filter { !it.isSystem },
                recentlyDeleted = photos.filter { it.isDeleted }
            )
        }
    }

    fun onAlbumClick(albumId: Long) {
        // luego navegarás al detalle del álbum
    }
}
