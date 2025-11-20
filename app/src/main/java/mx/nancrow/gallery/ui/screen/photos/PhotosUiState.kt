package mx.nancrow.gallery.ui.screen.photos

import mx.nancrow.gallery.data.model.Photo

data class PhotosUiState(
    val photos: List<Photo> = emptyList(),
    val selectedPhotoIds: Set<Long> = emptySet()
)
