package mx.nancrow.gallery.data.repository

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import javax.inject.Inject

class MediaStoreGalleryRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : GalleryRepository {

    override suspend fun getAllPhotos(): List<Photo> {
        val photos = mutableListOf<Photo>()

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} DESC"

        val query = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )

        query?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
            val bucketIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
            val bucketNameColumn =
                cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val date = cursor.getLong(dateColumn)
                val bucketId = cursor.getLong(bucketIdColumn)
                val bucketName = cursor.getString(bucketNameColumn)

                val uri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id.toString()
                )

                photos.add(
                    Photo(
                        id = id,
                        uri = uri.toString(),
                        dateTaken = date,
                        albums = emptyList(),
                        isPinned = false,
                        isDeleted = false,
                        bucketId = bucketId,
                        bucketName = bucketName
                    )
                )
            }
        }

        return photos
    }


    override suspend fun getPhotoById(id: Long): Photo? {
        return getAllPhotos().find { it.id == id }
    }

    override suspend fun getAlbums(): List<Album> {
        // A partir de las fotos, agrupamos por bucket
        val photos = getAllPhotos()

        return photos
            .filter { it.bucketId != null }
            .groupBy { it.bucketId!! }
            .map { (bucketId, bucketPhotos) ->
                val first = bucketPhotos.first()
                Album(
                    id = bucketId,
                    name = first.bucketName ?: "Sin nombre",
                    coverUri = first.uri,
                    isSystem = true
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    override suspend fun getPhotosByAlbum(albumId: Long): List<Photo> {
        return getAllPhotos().filter { it.bucketId == albumId }
    }



}
