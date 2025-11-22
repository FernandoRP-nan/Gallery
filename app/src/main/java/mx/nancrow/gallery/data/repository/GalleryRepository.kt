// mx/nancrow/gallery/data/repository/GalleryRepository.kt
package mx.nancrow.gallery.data.repository

import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo

interface GalleryRepository {

    // --------- FOTOS ----------
    suspend fun getAllPhotos(): List<Photo>
    suspend fun getPhotoById(id: Long): Photo?

    // --------- ÁLBUMES ----------
    suspend fun getAlbums(): List<Album>
    suspend fun getPhotosByAlbum(albumId: Long): List<Photo>

    // --------- ESTADO DE FOTO (ROOM) ----------
    suspend fun setPinned(photoId: Long, pinned: Boolean)
    suspend fun setDeleted(photoId: Long, deleted: Boolean)

    // --------- ÁLBUMES PERSONALIZADOS ----------
    suspend fun createCustomAlbum(name: String, parentId: Long? = null): Long

    suspend fun addPhotoToAlbum(photoId: Long, albumId: Long)
    suspend fun removePhotoFromAlbum(photoId: Long, albumId: Long)
    suspend fun getAlbumIdsForPhoto(photoId: Long): List<Long>
    suspend fun togglePhotoInAlbum(photoId: Long, albumId: Long)

    suspend fun moveMediaToAlbumFolder(
        photoId: Long,
        albumId: Long
    ): MoveResult

    // ---------- NUEVO: soporte para paging en Fotos ----------
    /**
     * Página de fotos para la pantalla principal (Fotos).
     * Sólo debería devolver fotos que NO estén marcadas como eliminadas.
     */
    suspend fun getPhotosPage(offset: Int, limit: Int): List<Photo>

    /**
     * Número total de fotos visibles en la pantalla principal.
     * (normalmente, "no eliminadas").
     */
    suspend fun getPhotosCount(): Int
}
