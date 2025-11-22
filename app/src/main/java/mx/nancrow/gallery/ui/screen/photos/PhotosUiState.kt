package mx.nancrow.gallery.ui.screen.photos


data class PhotosUiState(
    val selectedPhotoIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
