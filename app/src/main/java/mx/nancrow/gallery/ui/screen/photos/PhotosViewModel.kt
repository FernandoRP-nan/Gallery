package mx.nancrow.gallery.ui.screen.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import mx.nancrow.gallery.data.repository.GalleryRepository
import javax.inject.Inject

@HiltViewModel
class PhotosViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotosUiState())
    val uiState: StateFlow<PhotosUiState> = _uiState

    // 🔹 Flow de PagingData que alimenta el grid
    val pagedPhotos: Flow<PagingData<mx.nancrow.gallery.data.model.Photo>> =
        Pager(
            config = PagingConfig(
                pageSize = 60,          // puedes ajustar
                initialLoadSize = 60,
                prefetchDistance = 30,
                enablePlaceholders = false
            )
        ) {
            PhotosPagingSource(repository)
        }.flow
            .cachedIn(viewModelScope)

    // ---------- Selección múltiple ----------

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
        // Por ahora solo limpiamos selección y dejamos el TODO
        // Más adelante puedes usar repository.togglePhotoInAlbum(...)
        val current = _uiState.value
        val ids = current.selectedPhotoIds
        // TODO: implementar cambio real de álbum (lógico/físico)
        _uiState.value = current.copy(selectedPhotoIds = emptySet())
    }

    fun deleteSelected() {
        val current = _uiState.value
        val ids = current.selectedPhotoIds

        viewModelScope.launch {
            try {
                // Marcamos como eliminadas en Room (el tab de Fotos no las mostrará)
                ids.forEach { id ->
                    repository.setDeleted(id, true)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Error al eliminar"
                )
            } finally {
                _uiState.value = _uiState.value.copy(
                    selectedPhotoIds = emptySet()
                )
            }
        }
    }
}
