// mx/nancrow/gallery/data/repository/DefaultGalleryRepository.kt
package mx.nancrow.gallery.data.repository

import mx.nancrow.gallery.data.datasource.MediaStoreDataSource
import mx.nancrow.gallery.data.local.dao.PhotoStateDao
import mx.nancrow.gallery.data.local.dao.AlbumDao
import mx.nancrow.gallery.data.local.entity.CustomAlbumEntity
import mx.nancrow.gallery.data.local.entity.PhotoAlbumCrossRef
import mx.nancrow.gallery.data.local.entity.PhotoStateEntity
import mx.nancrow.gallery.data.mappers.toDomain
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import javax.inject.Inject

class DefaultGalleryRepository @Inject constructor(
    private val mediaStore: MediaStoreDataSource,
    private val photoStateDao: PhotoStateDao,
    private val albumDao: AlbumDao
) : GalleryRepository {

    override suspend fun getAllPhotos(): List<Photo> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }

        return mediaPhotos.map { m ->
            val state = states[m.id]
            m.toDomain(state)
        }
    }

    override suspend fun getPhotoById(id: Long): Photo? {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }

        val media = mediaPhotos.firstOrNull { it.id == id } ?: return null
        val state = states[id]
        return media.toDomain(state)
    }

    override suspend fun getAlbums(): List<Album> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()

        // 🔹 Álbumes del sistema (buckets de MediaStore)
        val systemAlbums = mediaPhotos
            .filter { it.bucketId != null }
            .groupBy { it.bucketId!! }
            .map { (bucketId, photosInBucket) ->
                val first = photosInBucket.first()
                Album(
                    id = bucketId,
                    name = first.bucketName ?: "Sin nombre",
                    coverUri = first.uri,
                    isSystem = true,
                    parentId = null,
                    isCustom = false
                )
            }

        // 🔹 Álbumes personalizados (Room)
        val customAlbumEntities = albumDao.getAllAlbums()
        val customAlbums = customAlbumEntities.map { entity ->
            val coverUri = entity.coverPhotoId?.let { coverId ->
                mediaPhotos.firstOrNull { it.id == coverId }?.uri
            }
            Album(
                id = entity.id,
                name = entity.name,
                coverUri = coverUri,
                isSystem = false,
                parentId = entity.parentId,
                isCustom = true
            )
        }

        return (systemAlbums + customAlbums)
            .sortedBy { it.name.lowercase() }
    }

    override suspend fun getPhotosByAlbum(albumId: Long): List<Photo> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }

        // ¿Es un álbum personalizado?
        val customAlbum = albumDao.getAlbumById(albumId)

        val filteredMedia = if (customAlbum != null) {
            val ids = albumDao.getPhotoIdsForAlbum(albumId).toSet()
            mediaPhotos.filter { it.id in ids }
        } else {
            // Bucket del sistema
            mediaPhotos.filter { it.bucketId == albumId }
        }

        return filteredMedia.map { m ->
            val state = states[m.id]
            m.toDomain(state)
        }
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

    override suspend fun createCustomAlbum(name: String, parentId: Long?): Long {
        val entity = CustomAlbumEntity(
            name = name,
            parentId = parentId,
            coverPhotoId = null
        )
        return albumDao.insertAlbum(entity)
    }

    override suspend fun addPhotoToCustomAlbum(photoId: Long, albumId: Long) {
        val crossRef = PhotoAlbumCrossRef(
            albumId = albumId,
            photoId = photoId
        )
        albumDao.insertPhotoAlbumCrossRef(crossRef)
    }
}
