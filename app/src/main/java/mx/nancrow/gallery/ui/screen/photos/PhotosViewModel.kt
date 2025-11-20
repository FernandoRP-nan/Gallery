package mx.nancrow.gallery.ui.screen.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.nancrow.gallery.data.repository.FakeGalleryRepository
import mx.nancrow.gallery.data.repository.GalleryRepository
import javax.inject.Inject

@HiltViewModel
class PhotosViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotosUiState())
    val uiState: StateFlow<PhotosUiState> = _uiState

    init {
        loadPhotos()
    }

    private fun loadPhotos() {
        viewModelScope.launch {
            val photos = repository.getAllPhotos()
            _uiState.value = _uiState.value.copy(photos = photos)
        }
    }

    fun toggleSelection(photoId: Long) {
        val current = _uiState.value
        val newSelection = current.selectedPhotoIds.toMutableSet().apply {
            if (contains(photoId)) remove(photoId) else add(photoId)
        }
        _uiState.value = current.copy(selectedPhotoIds = newSelection)
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(selectedPhotoIds = emptySet())
    }

    fun moveSelectedToAlbum(albumId: Long) {
        val current = _uiState.value
        val updatedPhotos = current.photos.map { photo ->
            if (photo.id in current.selectedPhotoIds) {
                photo.copy(albums = (photo.albums + albumId).distinct())
            } else photo
        }
        _uiState.value = current.copy(
            photos = updatedPhotos,
            selectedPhotoIds = emptySet()
        )
    }

    fun deleteSelected() {
        val current = _uiState.value
        val updatedPhotos = current.photos.map { photo ->
            if (photo.id in current.selectedPhotoIds) {
                photo.copy(isDeleted = true)
            } else photo
        }
        _uiState.value = current.copy(
            photos = updatedPhotos,
            selectedPhotoIds = emptySet()
        )
    }
}
