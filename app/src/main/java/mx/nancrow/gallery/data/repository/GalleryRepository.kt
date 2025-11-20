package mx.nancrow.gallery.data.repository

import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo

interface GalleryRepository {
    suspend fun getAllPhotos(): List<Photo>
    suspend fun getPhotoById(id: Long): Photo?
    suspend fun getAlbums(): List<Album>
    suspend fun getPhotosByAlbum(albumId: Long): List<Photo>
}
