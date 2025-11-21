package mx.nancrow.gallery.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.repository.GalleryRepository
import javax.inject.Inject

data class PhotoDetailUiState(
    val photo: Photo? = null,
    val targetAlbums: List<Album> = emptyList()
)

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoDetailUiState())
    val uiState: StateFlow<PhotoDetailUiState> = _uiState

    fun loadPhoto(photoId: Long) {
        viewModelScope.launch {
            val photo = repository.getPhotoById(photoId)
            val albums = repository.getAlbums() // luego filtras los "especiales"
            _uiState.value = PhotoDetailUiState(
                photo = photo,
                targetAlbums = albums
            )
        }
    }

    fun togglePinned() {
        val photo = _uiState.value.photo ?: return
        viewModelScope.launch {
            repository.setPinned(photo.id, !photo.isPinned)
            loadPhoto(photo.id) // recarga estado
        }
    }

    fun deletePhoto() {
        val photo = _uiState.value.photo ?: return
        viewModelScope.launch {
            repository.setDeleted(photo.id, true)
            loadPhoto(photo.id)
        }
    }

    fun moveToAlbum(albumId: Long) {
        // esto ya será con tabla de albums personalizados más adelante
    }
}
