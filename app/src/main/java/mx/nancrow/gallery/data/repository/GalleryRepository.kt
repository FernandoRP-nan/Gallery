// mx/nancrow/gallery/data/repository/GalleryRepository.kt
package mx.nancrow.gallery.data.repository

import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo

interface GalleryRepository {

    // Lectura
    suspend fun getAllPhotos(): List<Photo>
    suspend fun getPhotoById(id: Long): Photo?
    suspend fun getAlbums(): List<Album>
    suspend fun getPhotosByAlbum(albumId: Long): List<Photo>

    // Estado persistente
    suspend fun setPinned(photoId: Long, pinned: Boolean)
    suspend fun setDeleted(photoId: Long, deleted: Boolean)
}
