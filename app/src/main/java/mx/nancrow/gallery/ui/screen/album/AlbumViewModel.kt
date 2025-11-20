// mx/nancrow/gallery/ui/screen/album/AlbumViewModel.kt
package mx.nancrow.gallery.ui.screen.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.repository.GalleryRepository
import javax.inject.Inject

data class AlbumUiState(
    val title: String = "",
    val photos: List<Photo> = emptyList()
)

@HiltViewModel
class AlbumViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlbumUiState())
    val uiState: StateFlow<AlbumUiState> = _uiState

    fun loadAlbum(albumId: Long) {
        viewModelScope.launch {
            val albums = repository.getAlbums()
            val album = albums.find { it.id == albumId }
            val photos = repository.getPhotosByAlbum(albumId)

            _uiState.value = AlbumUiState(
                title = album?.name ?: "Álbum",
                photos = photos
            )
        }
    }
}
