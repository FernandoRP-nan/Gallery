package mx.nancrow.gallery.ui.screen.detail

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.repository.FakeGalleryRepository
import mx.nancrow.gallery.data.repository.MediaStoreGalleryRepository
import javax.inject.Inject

data class PhotoDetailUiState(
    val photo: Photo? = null,
    val targetAlbums: List<Album> = emptyList()
)

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    private val repository: MediaStoreGalleryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PhotoDetailUiState())
    val uiState = _uiState

    suspend fun loadPhoto(photoId: Long) {
        val photo = repository.getPhotoById(photoId)
        _uiState.value = _uiState.value.copy(photo = photo)
    }

    fun deletePhoto() {
        val current = _uiState.value
        val photo = current.photo ?: return
        _uiState.value = current.copy(photo = photo.copy(isDeleted = true))
    }

    fun moveToAlbum(albumId: Long) {
        val current = _uiState.value
        val photo = current.photo ?: return
        _uiState.value = current.copy(
            photo = photo.copy(albums = (photo.albums + albumId).distinct())
        )
    }
}
