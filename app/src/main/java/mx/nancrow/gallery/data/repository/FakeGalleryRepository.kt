package mx.nancrow.gallery.data.repository

import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo

object FakeGalleryRepository {

    private val sampleAlbums = listOf(
        Album(id = 1L, name = "Favoritos"),
        Album(id = 2L, name = "Personas"),
        Album(id = 3L, name = "Viajes"),
        Album(id = 4L, name = "Eliminado", isSystem = true)
    )

    private val samplePhotos: List<Photo> = (1L..40L).map { id ->
        Photo(
            id = id,
            uri = "https://picsum.photos/600/600?random=$id",   // imágenes de prueba
            dateTaken = System.currentTimeMillis() - id * 86_400_000L,
            albums = if (id % 5 == 0L) listOf(1L) else emptyList(),
            isPinned = id % 7 == 0L
        )
    }

    fun getAllPhotos(): List<Photo> = samplePhotos

    fun getPhotoById(id: Long): Photo? = samplePhotos.find { it.id == id }

    fun getAlbums(): List<Album> = sampleAlbums
}
