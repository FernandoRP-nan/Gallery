package mx.nancrow.gallery.ui.screen.organize

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.nancrow.gallery.data.model.OrganizeSection
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.repository.GalleryRepository
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class OrganizeUiState(
    val sections: List<OrganizeSection> = emptyList(),
    val selectedPhotoIds: Set<Long> = emptySet()
)

@HiltViewModel
class OrganizeViewModel @Inject constructor(
    private val repository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrganizeUiState())
    val uiState: StateFlow<OrganizeUiState> = _uiState

    init {
        loadSections()
    }

    private fun loadSections() {
        viewModelScope.launch {
            val photos = repository.getAllPhotos()
                .filter { it.albums.isEmpty() && !it.isDeleted }

            _uiState.value = OrganizeUiState(sections = buildSections(photos))
        }
    }

    private fun buildSections(photos: List<Photo>): List<OrganizeSection> {
        val sorted = photos.sortedByDescending { it.dateTaken }
        val formatter = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

        return sorted
            .groupBy { formatter.format(Date(it.dateTaken)) }
            .map { (month, list) ->
                OrganizeSection(
                    title = month.replaceFirstChar { it.uppercase() },
                    photos = list
                )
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

    fun deleteSelected() {
        _uiState.value = _uiState.value.copy(selectedPhotoIds = emptySet())
    }
}
