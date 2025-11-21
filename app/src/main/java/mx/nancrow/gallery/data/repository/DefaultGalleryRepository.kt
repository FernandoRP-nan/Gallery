// mx/nancrow/gallery/data/repository/DefaultGalleryRepository.kt
package mx.nancrow.gallery.data.repository

import mx.nancrow.gallery.data.local.dao.PhotoStateDao
import mx.nancrow.gallery.data.local.entity.PhotoStateEntity
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.datasource.MediaStoreDataSource
import javax.inject.Inject

class DefaultGalleryRepository @Inject constructor(
    private val mediaStore: MediaStoreDataSource,
    private val photoStateDao: PhotoStateDao
) : GalleryRepository {

    override suspend fun getAllPhotos(): List<Photo> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }

        return mediaPhotos.map { m ->
            val s = states[m.id]
            Photo(
                id = m.id,
                uri = m.uri,
                dateTaken = m.dateTaken,
                bucketId = m.bucketId,
                bucketName = m.bucketName,
                sizeBytes = m.sizeBytes,
                mimeType = m.mimeType,
                durationMillis = m.durationMillis,
                // por ahora no tenemos álbumes personalizados en Room:
                albums = emptyList(),
                isPinned = s?.isPinned ?: false,
                isDeleted = s?.isDeleted ?: false,
                tags = emptyList()
            )
        }
    }


    override suspend fun getPhotoById(id: Long): Photo? {
        return getAllPhotos().find { it.id == id }
    }

    override suspend fun getAlbums(): List<Album> {
        // agrupamos por bucket desde MediaStore
        return mediaStore.getAlbumsFromBuckets()
    }

    override suspend fun getPhotosByAlbum(albumId: Long): List<Photo> {
        return getAllPhotos().filter { it.bucketId == albumId }
    }

    override suspend fun setPinned(photoId: Long, pinned: Boolean) {
        val current = photoStateDao.getById(photoId)
        val newState = (current ?: PhotoStateEntity(id = photoId))
            .copy(isPinned = pinned)
        photoStateDao.upsert(newState)
    }

    override suspend fun setDeleted(photoId: Long, deleted: Boolean) {
        val current = photoStateDao.getById(photoId)
        val newState = (current ?: PhotoStateEntity(id = photoId))
            .copy(isDeleted = deleted)
        photoStateDao.upsert(newState)
    }
}
