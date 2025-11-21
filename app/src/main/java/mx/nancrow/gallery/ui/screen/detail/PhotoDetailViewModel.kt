// mx/nancrow/gallery/ui/screen/detail/PhotoDetailViewModel.kt
package mx.nancrow.gallery.ui.screen.detail

import android.util.Log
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

private const val TAG_MOVE = "MOVE_DEBUG"

data class PhotoDetailUiState(
    val photo: Photo? = null,
    val targetAlbums: List<Album> = emptyList(),
    val albumIdsForPhoto: Set<Long> = emptySet(),
    val pendingDeleteRequest: android.content.IntentSender? = null
)

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoDetailUiState())
    val uiState: StateFlow<PhotoDetailUiState> = _uiState

    fun loadPhoto(photoId: Long) {
        viewModelScope.launch {
            Log.d(TAG_MOVE, "loadPhoto(photoId=$photoId)")
            val photo = repository.getPhotoById(photoId)
            val albums = repository.getAlbums()
            val albumIdsForPhoto = repository.getAlbumIdsForPhoto(photoId).toSet()

            Log.d(
                TAG_MOVE,
                "loadPhoto: foto=${photo?.id}, albumsTotal=${albums.size}, albumIdsForPhoto=$albumIdsForPhoto"
            )

            _uiState.value = PhotoDetailUiState(
                photo = photo,
                targetAlbums = albums,
                albumIdsForPhoto = albumIdsForPhoto
            )
        }
    }

    fun togglePinned() {
        val photo = _uiState.value.photo ?: run {
            Log.e(TAG_MOVE, "togglePinned: photo null")
            return
        }
        viewModelScope.launch {
            val newPinned = !photo.isPinned
            Log.d(TAG_MOVE, "togglePinned(photoId=${photo.id}) → $newPinned")
            repository.setPinned(photo.id, newPinned)
            loadPhoto(photo.id)
        }
    }

    fun deletePhoto() {
        val photo = _uiState.value.photo ?: run {
            Log.e(TAG_MOVE, "deletePhoto: photo null")
            return
        }
        viewModelScope.launch {
            Log.d(TAG_MOVE, "deletePhoto(photoId=${photo.id})")
            repository.setDeleted(photo.id, true)
            _uiState.value = _uiState.value.copy(
                photo = photo.copy(isDeleted = true)
            )
        }
    }

    /**
     * 🔹 LLAMAR ESTA FUNCIÓN desde PhotoDetailScreen cuando el usuario pulse un álbum.
     * Aquí se invoca el movimiento físico en el repositorio.
     */
    fun moveToAlbumPhysically(albumId: Long) {
        val photo = _uiState.value.photo ?: run {
            Log.e(TAG_MOVE, "moveToAlbumPhysically: photo null, no se puede mover")
            return
        }

        Log.d(TAG_MOVE, "ViewModel.moveToAlbumPhysically(photoId=${photo.id}, albumId=$albumId)")

        viewModelScope.launch {
            try {
                val result = repository.moveMediaToAlbumFolder(
                    photoId = photo.id,
                    albumId = albumId
                )
                Log.d(TAG_MOVE, "moveMediaToAlbumFolder result = $result")

                // Actualizamos set de álbunes lógicos donde está la foto (si usas también asociación en DB)
                val newAlbumIds = repository.getAlbumIdsForPhoto(photo.id)
                Log.d(TAG_MOVE, "Álbumes lógicos para foto ${photo.id} = $newAlbumIds")

                _uiState.value = _uiState.value.copy(
                    albumIdsForPhoto = newAlbumIds.toSet()
                )

                // Si el repositorio devuelve un IntentSender para borrar el original:
                if (result.deleteRequest != null) {
                    Log.d(TAG_MOVE, "Tenemos deleteRequest, lo ponemos en estado")
                    _uiState.value = _uiState.value.copy(
                        pendingDeleteRequest = result.deleteRequest
                    )
                } else {
                    Log.d(TAG_MOVE, "Sin deleteRequest, solo se copió/registró el archivo nuevo.")
                }
            } catch (e: Exception) {
                Log.e(TAG_MOVE, "EXCEPCIÓN en moveToAlbumPhysically", e)
            }
        }
    }

    fun clearPendingDeleteRequest() {
        Log.d(TAG_MOVE, "clearPendingDeleteRequest()")
        _uiState.value = _uiState.value.copy(pendingDeleteRequest = null)
    }
}
